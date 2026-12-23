# Frontend

## Pages

/login 登录表单
/connections 显示 Box 连接状态，提供 Connect、Disconnect、Reconnect 按钮
/files 浏览文件夹、上传、下载，显示加载和错误状态

## 点击 "Connect Box" 时的分工

前端：把浏览器跳转到后端的 /api/connections/box/start
后端：生成 state 和 PKCE 参数，重定向到 Box
用户：在 Box 页面登录并同意
Box：带着 code 重定向回后端
后端：校验 state，用 code 换 token，加密存储，再重定向到 /connections
前端：重新请求连接状态，显示 "Connected"
