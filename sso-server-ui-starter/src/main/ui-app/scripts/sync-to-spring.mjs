import { cpSync, existsSync, rmSync } from "node:fs";
import { dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const currentDir = dirname(fileURLToPath(import.meta.url));
const projectRoot = resolve(currentDir, "..");
const exportDir = resolve(projectRoot, "out");
const targetDir = resolve(projectRoot, "../resources/static");

const resetTargets = [
  "_next",
  "index.html",
  "404.html",
  "login",
  "register",
  "sso"
];

for (const entry of resetTargets) {
  const target = resolve(targetDir, entry);
  if (existsSync(target)) {
    rmSync(target, { recursive: true, force: true });
  }
}

cpSync(exportDir, targetDir, { recursive: true });
console.log(`Synced exported UI from ${exportDir} to ${targetDir}`);
