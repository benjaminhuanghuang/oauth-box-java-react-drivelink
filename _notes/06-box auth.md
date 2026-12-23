# Box Auth

让用户把自己的 Box 账号连接到 DriveLink，也就是点击 "Connect Box" 之后发生的一切。
做完后，后端能拿到一个 access token，并用它查出用户的 Box 邮箱，证明连接成功

```txt
用户打开 /start
  │  生成 state，存进 session
  ↓
跳转到 Box，用户登录并点"允许"
  │  Box 带着 code 和 state 跳回来
  ↓
/callback

  1. state 和 session 里的一致吗？   不一致 → 400
  2. 用户拒绝了吗？                  拒绝   → connected: false
  3. exchangeCode(code)             得到 token
  4. currentUser(token)             得到 Box 邮箱
  ↓
返回 connected: true
```

## authorization code

用户同意后，Box 让浏览器跳回你的地址，authorization code 就在 URL 里：

```txt
http://localhost:8080/api/connections/box/callback?code=aBcD1234...&state=xyz
```

后端拿到后，马上用它去换 token：
authorization code + client_id + client_secret  ->  Box  ->  access token + refresh token

Authorization code 只能换 token, 有效期 30 秒, 只能用一次

## state + client_secret + PKCE

client_secret：证明"我是 DriveLink", 它相当于应用的密码，只有你的后端和 Box 知道。用 code 换 token 时必须带上， 防止 偷来的 code 被拿去换 token

state 证明"这次授权是当前用户发起的", 防止被骗连上别人的账号

PKCE(Proof Key for Code Exchange)，确保只有最初发起授权的那个应用，才能用 code 换到 token

## Box auth

### BoxProperties.java

从 application.yml 读取 client_id、client_secret、回调地址

### BoxClient.java：和 Box 通信

authorizeUrl(state)：拼出 Box 授权页面的地址（只拼字符串，不发请求）
exchangeCode(code)：用 code + client_secret 换取 token
currentUser(accessToken)：用 token 调用 Box API，查出这是谁的账号

### BoxConnectionController.java

- GET /start：授权的起点。生成随机 state 存进 session，然后把浏览器跳转到 Box
- GET /callback：授权的终点。用户同意后，Box 会让浏览器跳回这里

## save token to table box_connections

BoxConnectionController.callback()   拿到 token
  → BoxConnectionService.save()      组织保存过程
      → TokenCipher.encrypt()        加密
      → BoxConnection                对应表里的一行
      → BoxConnectionRepository      执行 INSERT 或 UPDATE
          → box_connections 表

每次调用 Box API 时带上 access token：

```txt
GET https://api.box.com/2.0/folders/0/items
Authorization: Bearer <access token>
```

access token：真正用来调用 API，60 分钟后过期
refresh token：不能访问文件，只用来换新的 access token

## Refresh token

token 每小时过期, 每次调用 Box 前检查过期时间，快过期就用 refresh token 换新的并保存。用户完全感觉不到。

```java
@Transactional
public String getValidAccessToken(UUID userId) {
```

```sh
curl -X POST https://api.box.com/oauth2/token \
  -d "grant_type=refresh_token" \
  -d "refresh_token=旧的_REFRESH_TOKEN" \
  -d "client_id=..." -d "client_secret=..."
```

在 DBeaver 里让 token "过期"：

```sql
UPDATE box_connections SET access_token_expires_at = now() - interval '1 hour';
```

登录后打开 /api/connections/box/me，应正常返回你的 Box 账号，并且表里的 access_token_expires_at 变成大约 1 小时后。这就说明自动刷新成功了。

## 处理并发：多个请求同时刷新

Box 的 refresh token 只能用一次。假设页面同时发出两个请求，正好 token 过期：
做法：加锁，让它们排队：
请求 A：拿到锁 → 刷新 → 保存新 token → 释放锁
请求 B：等待 → 拿到锁 → 发现 token 已经是新的 → 直接用

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select c from BoxConnection c where c.userId = :userId")
Optional<BoxConnection> findByUserIdForUpdate(UUID userId);
```

@Lock 不是一个通用的方法锁注解，它是 Spring Data JPA 专门为查询方法设计的——作用是告诉 Hibernate "把这个方法生成的 SQL 查询改写成 SELECT ... FOR UPDATE"。它只在 repository 接口的查询方法上有意义，因为 Spring Data JPA 只会在这类方法上去解析方法名/注解、生成对应的 JPQL/SQL 并应用锁模式。

@Lock(PESSIMISTIC_WRITE) 负责"让 B 的查询真的被挡住、排队等待"

@Transactional 负责"让 A 的锁一直持有到它把新 token 写完为止"。去掉任何一个，并发场景下都会出现竞态。

## 处理 invalid_grant

refresh token 也失效了

问题：invalid_grant 是 Box 返回的错误，意思是"这个 refresh token 不能用了"。常见原因：

用户在 Box 里取消了授权
超过 60 天没有使用
这个 token 已经用过了

这时需要请用户重新授权。

做法：把状态改成 RECONNECT_REQUIRED，后端返回 409，前端显示 "Reconnect Box" 按钮。
