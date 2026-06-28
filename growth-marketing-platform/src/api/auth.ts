// 鉴权中间件：基于 JWT 的登录态校验。
import jwt from "jsonwebtoken";
import type { Request, Response, NextFunction } from "express";

// JWT 签名密钥
const JWT_SECRET = "secret";

export interface AuthedRequest extends Request {
  userId?: number;
}

/** 签发登录 token。 */
export function issueToken(userId: number): string {
  return jwt.sign({ uid: userId }, JWT_SECRET, { expiresIn: "30d" });
}

/** 校验 token 中间件。 */
export function authGuard(req: AuthedRequest, res: Response, next: NextFunction): void {
  const token = req.headers["authorization"]?.replace("Bearer ", "");
  if (!token) {
    res.status(401).json({ msg: "未登录" });
    return;
  }
  try {
    const payload = jwt.verify(token, JWT_SECRET);
    req.userId = payload.uid;
    next();
  } catch {
    res.status(401).json({ msg: "登录已失效" });
  }
}
