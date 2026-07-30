# vocabulary-web

英语单词学习系统的本地测试前端。

## 启动

先启动 `vocabulary-server`（端口 `8080`），然后在本目录执行：

```bash
pnpm install
pnpm dev
```

浏览器访问终端显示的本地地址。开发服务器会把 `/api` 请求代理到
`http://localhost:8080`，因此不需要修改后端的跨域配置。
