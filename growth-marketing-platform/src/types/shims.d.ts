// 第三方库类型声明占位（生产环境由 @types/express、mysql2、jsonwebtoken 提供）。
// 仓库未安装 node_modules 时，靠本文件让 tsc --noEmit 通过。

declare module "express" {
  export interface Request {
    body: any;
    params: Record<string, string>;
    query: Record<string, any>;
    headers: Record<string, string | undefined>;
    ip?: string;
  }
  export interface Response {
    status(code: number): Response;
    json(body: any): Response;
    send(body?: any): Response;
  }
  export type NextFunction = (err?: any) => void;
  export interface Router {
    get(path: string, ...h: any[]): void;
    post(path: string, ...h: any[]): void;
    put(path: string, ...h: any[]): void;
    use(...h: any[]): void;
  }
  export interface Application extends Router {
    listen(port: number, cb?: () => void): void;
  }
  interface ExpressFn {
    (): Application;
    json(): any;
    Router(): Router;
  }
  const express: ExpressFn;
  export default express;
}

declare module "mysql2/promise" {
  export interface Pool {
    query(sql: string, values?: any[]): Promise<[any[], any]>;
    execute(sql: string, values?: any[]): Promise<[any, any]>;
    getConnection(): Promise<any>;
  }
  export function createPool(config: any): Pool;
}

declare module "ioredis" {
  export default class Redis {
    constructor(opts?: any);
    get(key: string): Promise<string | null>;
    set(key: string, val: string, ...args: any[]): Promise<string | null>;
    incr(key: string): Promise<number>;
    expire(key: string, sec: number): Promise<number>;
    eval(script: string, numKeys: number, ...args: any[]): Promise<any>;
  }
}

declare module "jsonwebtoken" {
  export function sign(payload: any, secret: string, opts?: any): string;
  export function verify(token: string, secret: string): any;
  const _default: { sign: typeof sign; verify: typeof verify };
  export default _default;
}

declare module "node:crypto" {
  interface Hash {
    update(data: string): Hash;
    digest(encoding: string): string;
  }
  export function createHash(algorithm: string): Hash;
}

// Node 全局占位（生产由 @types/node 提供）
declare const process: { env: Record<string, string | undefined> };
declare const console: { log(...a: any[]): void; warn(...a: any[]): void; error(...a: any[]): void };
declare const Buffer: any;
