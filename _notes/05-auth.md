# Auth

SecurityConfig 标了 @Configuration 被 DriveLinkServerApplication 的 @SpringBootApplication 组件扫描到，启动时自动加载。

filterChain(HttpSecurity http) 返回的 SecurityFilterChain——Spring Boot 的 Spring Security 自动配置检测到你自定义了这个 bean，就放弃默认规则，改用这里定义的 CORS/CSRF/authorizeHttpRequests 规则，接管进 Servlet 的 filter 链，每个请求都会经过。

authenticationManager(...)、passwordEncoder()、restClientBuilder()——谁的构造函数按类型声明依赖这些类型，Spring 就自动注入给谁（比如 AuthController 注入 AuthenticationManager，DaoAuthenticationProvider 和 AuthController 都注入 PasswordEncoder）

## Session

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

### Register 复用 Login

registerMutation 的 onSuccess 不是直接跳转,而是 loginMutation.mutate({ email, password })——注册成功后自动拿同一份 email/password 再走一遍登录流程,不需要用户注册完再手动登录。
开发时 Vite 在 5173 端口，后端在 8080，到时会用 Vite 的 proxy 转发 /api，让浏览器看起来是同源。

### API call

前端和后端同源时，浏览器会自动带 cookie，什么都不用加：

```js
const res = await fetch("/api/files");
if (res.status === 401) {
  // 跳转到 /login
}
```

### Protect route (Declarative Mode)

React Router 的规则是子路由能不能渲染，取决于父路由的 element 是否 渲染 `<Outlet/>`, `<Outlet/>` 在 AppLayout.tsx 里）。真正的拦截点就在 RequireAuth。

```jsx
<Routes>
  <Route path="/login" element={<LoginPage />} />     
  <Route element={<RequireAuth><AppLayout /></RequireAuth>}>  {/* Protect route */}
    <Route path="/connections" element={<ConnectionsPage />} />
  </Route>
</Routes>
```

### Check login

组件顶部 useCurrentUser() 查一次 /me，如果已经有 session（user 非空），navigate to "/connections"，登录表单都不渲染——这样已登录的人直接打开 /login 也会被弹走。

### React 的 state 刷新后会清空

假设登录后这样记录用户：

```js
const [user, setUser] = useState(null);
setUser({ email: "test@example.com" });   // 登录成功后
```

state 存在当前页面的内存里。按 F5 刷新，浏览器会重新加载页面、从头运行 JavaScript，user 又变回初始值 null。所以 React 以为没人登录，但其实后端的 session 还在。

不能用js code `document.cookie`检查 cookie, 因为设置了 HttpOnly，JavaScript 读不到它。cookie 还在浏览器里，发请求时也会自动带上，但是代码读不到。

解决办法：页面加载时请求 /api/auth/me
被三个地方的组件调用这个 useCurrentUser() hook 触发：RequireAuth.tsx, AppLayout.tsx,  LoginPage.tsx:13

不能把登录状态存到 localStorage, 刷新后确实还在，但可能和实际不符：后端重启或 session 过期后，localStorage 仍显示已登录。直接问后端，答案才准确。
