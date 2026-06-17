# API-MCP-SERVICE

**Model Context Protocol (MCP) Server for Banking APP**

This service acts as an MCP bridge, exposing the Auth Service and KYC Service functionalities as AI-callable tools via the Model Context Protocol.

## Architecture

```
AI Assistant (VS Code Copilot / Claude Desktop)
        │
        │ MCP Protocol (HTTP/SSE)
        ▼
┌─────────────────────────────────────┐
│       API-MCP-SERVICE (:8083)       │
│                                     │
│  Tools:                             │
│  ├── generateAuthToken              │
│  └── checkKyc(panNumber)            │
│                                     │
│  Integration Layer (RestTemplate)   │
└──────────┬──────────────┬───────────┘
           │              │
     HTTP REST       HTTP REST
           │              │
           ▼              ▼
┌──────────────┐ ┌────────────────┐
│ AUTH-SERVICE  │ │  KYC-SERVICE   │
│   (:8081)    │ │    (:8082)     │
└──────────────┘ └────────────────┘
```

## Prerequisites

- Java 17+
- Maven 3.8+
- API-AUTH-SERVICE running on port 8081
- API-KYC-SERVICE running on port 8082

## Quick Start

### 1. Build the project

```bash
cd API-MCP-SERVICE
mvn clean install -DskipTests
```

### 2. Run the service

```bash
mvn spring-boot:run
```

The MCP server will start on **port 8083**.

### 3. Verify the service

```bash
# Health check
curl http://localhost:8083/api/v1/mcp/health

# Service info
curl http://localhost:8083/api/v1/mcp/info
```

## MCP Tools

### 1. `generateAuthToken`
Generates an authentication access token by calling the Auth Service.

### 2. `checkKyc(panNumber)`
Checks KYC details for a given PAN number. This tool automatically:
1. Generates an auth token from the Auth Service
2. Uses the token to query the KYC Service
3. Returns the complete KYC information

**Example prompt in VS Code Copilot:**
```
Check kyc for pan: BBBPK1234Z
```

## MCP Client Configuration

### VS Code Copilot

Add to your VS Code `settings.json` or `.vscode/mcp.json`:

```json
{
  "servers": {
    "banking-mcp-server": {
      "url": "http://localhost:8083",
      "type": "http",
      "headers": {
        "Content-Type": "application/json",
        "X-Client-Key": "kyc-service-client-key",
        "X-Client-Secret": "kyc-service-client-secret"
      }
    }
  }
}
```

### Claude Desktop

Add to your Claude Desktop `claude_desktop_config.json`:

```json
{
  "mcpServers": {
    "banking-mcp-server": {
      "url": "http://localhost:8083",
      "type": "http",
      "headers": {
        "Content-Type": "application/json",
        "X-Client-Key": "kyc-service-client-key",
        "X-Client-Secret": "kyc-service-client-secret"
      }
    }
  }
}
```

## Project Structure

```
API-MCP-SERVICE/
├── src/main/java/com/mihir/microservices/mcpservice/
│   ├── McpServiceApplication.java          # Main application class
│   ├── configuration/
│   │   ├── McpServiceProperties.java       # Service configuration properties
│   │   ├── McpServerConfig.java            # MCP tool registration
│   │   └── RestTemplateConfig.java         # HTTP client configuration
│   ├── constant/
│   │   └── McpConstants.java               # Application constants
│   ├── controller/
│   │   └── McpController.java              # Health & info endpoints
│   ├── dto/
│   │   ├── GenerateTokenRequest.java       # Auth token request DTO
│   │   ├── GenerateTokenResponse.java      # Auth token response DTO
│   │   ├── CheckKycRequest.java            # KYC check request DTO
│   │   └── CheckKycResponse.java           # KYC check response DTO
│   ├── exception/
│   │   ├── AuthServiceException.java       # Auth service errors
│   │   ├── KycServiceException.java        # KYC service errors
│   │   └── GlobalExceptionHandler.java     # Global error handler
│   ├── integration/
│   │   ├── AuthServiceClient.java          # HTTP client for Auth Service
│   │   └── KycServiceClient.java           # HTTP client for KYC Service
│   ├── service/
│   │   └── McpToolService.java             # MCP tools (@Tool annotated)
│   └── utility/
│       └── ValidationUtil.java             # PAN validation utilities
├── src/main/resources/
│   └── application.properties              # Application configuration
├── mcp-config.json                         # MCP client configuration
├── pom.xml                                 # Maven dependencies
└── README.md                               # This file
```

## Configuration Properties

| Property | Default | Description |
|---|---|---|
| `server.port` | `8083` | MCP service port |
| `mcp.service.auth-service-url` | `http://localhost:8081` | Auth Service URL |
| `mcp.service.kyc-service-url` | `http://localhost:8082` | KYC Service URL |
| `mcp.service.client-key` | `kyc-service-client-key` | Client key for authentication |
| `mcp.service.client-secret` | `kyc-service-client-secret` | Client secret for authentication |
| `mcp.service.connection-timeout` | `5000` | Connection timeout (ms) |
| `mcp.service.read-timeout` | `10000` | Read timeout (ms) |
