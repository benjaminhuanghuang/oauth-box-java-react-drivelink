# Box

注册开发者账号免费，附带 Developer Console 的使用权限

注册：account.box.com/signup/developer
控制台：account.box.com/developers/console

Create App
Console -> New App -> Name = DriveLink，Type = User -> Create

- User: 用户本人 Box 邮箱和密码 Box 的页面，DriveLink 看不到
- Server: 选 Server 的话没有 login 这一步，没有人输入用户名或密码。后端直接用应用自己的 credentials 向 Box 换 token。

Set App Redirect URI for Spring Boot backend
<http://localhost:8080/api/connections/box/callback>
<http://localhost:8080/api/connections/box/oauth2callback>
Some changes on the Configuration Page could not be saved.
Application Scopes : Read / Write all files and folders

## credentials

```env
BOX_CLIENT_ID=...
BOX_CLIENT_SECRET=...
```

## Test API

Create Developer Token on Configuration page，有效 60 分钟，

```sh
curl https://api.box.com/2.0/users/me -H "Authorization: Bearer YOUR_DEVELOPER_TOKEN"
```

## Token

Authorization code：只有 30 秒，后端收到后要马上换 token developer.box.com
Access token：60 分钟 developer.box.com
Refresh token：60 天内只能用一次，每次刷新都会换新的，也就是前面说的 rotation
