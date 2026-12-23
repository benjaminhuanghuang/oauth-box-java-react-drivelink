# Auth

email + password login，Session 存在 Spring Boot 的内存里

登录之后的 API call 靠 session cookie 验证，不再需要密码。

浏览器   GET /api/files
         Cookie: JSESSIONID=A1B2C3
           ↓
Spring   1. 用 ID 在内存里找 session
Security 2. 找到 → 取出登录用户；找不到 → 视为未登录
         3. 检查规则：anyRequest().authenticated()
              未登录 → 返回 401，不会进入 Controller
              已登录 → 放行
           ↓
Controller  用 principal 得到当前用户

这些步骤由 SecurityFilterChain 自动完成，你不用在每个接口里写验证代码。

## User

user/User.java
user/UserRepository.java

## Auth config

auth/SecurityConfig.java

SecurityConfig 是整个后端的安全规则中心，决定哪些接口需要登录、怎么验证密码、登录状态存在哪里
类比 Express，它就像写在所有路由前面的 auth middleware。

请求 → SecurityFilterChain → Controller
            ↓ 没登录
           401

- SecurityFilterChain 核心规则：谁能访问什么
- PasswordEncoder 用 BCrypt 对密码做 hash，数据库里不存明文
- UserDetailsService 告诉 Spring 怎么按 email 从 users 表找用户
- AuthenticationManager 验证邮箱和密码，内部会用到上面两个
- SecurityContextRepository 把登录状态存进 session，下次请求再取出来

SecurityFilterChain 里的规则

- permitAll()：注册和登录不需要登录就能访问
- anyRequest().authenticated()：其他接口一律要登录，新加的接口默认就受保护
- HttpStatusEntryPoint(401)：没登录时返回 401，而不是跳转到登录页，方便 React 处理
- logout：提供 /api/auth/logout，会清除 session
- csrf.disable()：暂时关闭，接前端时再打开

如果不写SecurityConfig 这个类,  项目里已经加了 Spring Security 这个 dependency，没有配置会用默认设置：
所有接口都要登录，并显示自带的登录页，用户名是 user，密码随机生成后打印在日志里

## Auth controller

auth/AuthController.java

## Config

```yml
server:
  servlet:
    session:
      cookie:
        http-only: true # js can not read this cookie
        same-site: lax # tell browser, don't add cookie when access POST on other site
        secure: true # use HTTPS, for prod
```

Server returns header

```txt
Set-Cookie: JSESSIONID=A1B2C3...; Path=/; HttpOnly; SameSite=Lax
```

## API permission check

Controller 加一个 Principal 参数，Spring 会自动传入：

```java
@GetMapping("/api/files")
List<FileItem> list(Principal principal) {
    String email = principal.getName();   // 当前登录用户的 email
    // 用 email 找到用户，再找到他的 Box 连接
}
```

一定要用 principal，不要相信前端传来的用户 ID。如果写成 /api/files?userId=5，别人把 5 改成 6 就能看到其他人的文件。

## Frontend

前端和后端同源时，浏览器会自动带 cookie，什么都不用加：

```js
const res = await fetch("/api/files");
if (res.status === 401) {
  // 跳转到 /login
}
```

开发时 Vite 在 5173 端口，后端在 8080，到时会用 Vite 的 proxy 转发 /api，让浏览器看起来是同源。
