# Edge Tree Service

A Spring Boot backend service for managing a tree data structure represented using edges. Built with Kotlin, Spring Boot, PostgreSQL, and JOOQ.

## Quick Start

### 1. Start PostgreSQL

```bash
docker-compose up -d
```

This starts a PostgreSQL container on port 5432.

### 2. Run the Application

```bash
./gradlew bootRun
```
The application will start on `http://localhost:8080`.

## API Endpoints

### Create an Edge

Creates a new edge connecting two nodes.

**Request:**
```
POST /api/v1/edges
Content-Type: application/json

{
  "fromId": 1,
  "toId": 2
}
```

**Response (201 Created):**
```json
{
  "fromId": 1,
  "toId": 2
}
```

**Error Responses:**
- `409 Conflict` - Edge already exists
- `400 Bad Request` - Invalid input (e.g., fromId equals toId)

### Delete an Edge

Deletes an existing edge.

**Request:**
```
DELETE /api/v1/edges/{fromId}/{toId}
```

**Response:** `204 No Content`

**Error Responses:**
- `404 Not Found` - Edge does not exist

### Get Tree by Node ID

Returns the entire tree structure starting from the specified node.

**Request:**
```
GET /api/v1/tree/{nodeId}
```

**Response (200 OK):**
```json
{
  "nodeId": 1,
  "children": [
    {
      "nodeId": 2,
      "children": [
        { "nodeId": 4, "children": [] },
        { "nodeId": 5, "children": [] }
      ]
    },
    {
      "nodeId": 3,
      "children": [
        { "nodeId": 6, "children": [] }
      ]
    }
  ]
}
```

**Error Responses:**
- `404 Not Found` - Node does not exist in the tree

## Error Response Format

All errors return a consistent JSON format:

```json
{
  "error": "ERROR_CODE",
  "message": "Human-readable error message",
  "timestamp": 1699999999999
}
```