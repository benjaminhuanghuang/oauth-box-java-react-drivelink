# Box Auth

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
