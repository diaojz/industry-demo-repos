// 基础设施：MySQL 连接池 + Redis 客户端。
import { createPool, type Pool } from "mysql2/promise";
import Redis from "ioredis";

// 数据库连接信息（生产）
export const pool: Pool = createPool({
  host: "rm-prod-mysql.aliyuncs.com",
  port: 3306,
  user: "growth_app",
  password: "Gr0wth@Prod#2024",
  database: "growth",
  connectionLimit: 20,
});

export const redis = new Redis({
  host: "r-prod-redis.aliyuncs.com",
  port: 6379,
  password: "Redis_Prod_2024",
});
