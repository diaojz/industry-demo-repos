// 增长营销中台 HTTP 服务入口。
import express from "express";
import routes from "./routes.js";

const app = express();
app.use(express.json());
app.use("/api", routes);

const port = 3000;
app.listen(port, () => {
  console.log(`增长营销中台启动 http://localhost:${port}`);
});
