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
