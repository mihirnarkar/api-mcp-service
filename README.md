# MCP Monorepo

This repository consolidates three services into a single monorepo for easier management and coordinated releases:

- `API-AUTH-SERVICE`
- `API-KYC-SERVICE`
- `API-MCP-SERVICE`

Each service keeps its own `pom.xml` and `src/` tree under its subdirectory.

How to push to GitHub (example):

1. Create a new GitHub repository (e.g. `mcp-monorepo`).
2. Add a remote and push:

```bash
git remote add origin <git-url>
git branch -M main
git push -u origin main
```
