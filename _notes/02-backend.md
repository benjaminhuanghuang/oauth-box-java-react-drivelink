# Backend

## Dependencies

- Spring Web: REST API
- Spring Security: login & session
- Spring Data JPA + PostgreSQL Driver
- Flyway: DB migration
- Validation：request validation

## Config

application.yml

```yml
spring:
  config:
    import: "optional:file:.env[.properties]"
  datasource:
    url: jdbc:postgresql://localhost:5432/drivelink
    username: drivelink
    password: drivelink
  jpa:
    hibernate:
      ddl-auto: validate
    open-in-view: false

box:
  client-id: ${BOX_CLIENT_ID}
  client-secret: ${BOX_CLIENT_SECRET}
  redirect-uri: http://localhost:8080/api/connections/box/callback

```

`import: "optional:file:../.env[.properties]"` 让 Spring Boot 启动时读取 .env 文件，加载 ${BOX_CLIENT_ID}
本地和线上可以用同一份配置, 所以用 optional:？ 部署到 Azure 时没有 .env 文件，这些值会通过环境变量传入，${BOX_CLIENT_ID} 同样能读到。
