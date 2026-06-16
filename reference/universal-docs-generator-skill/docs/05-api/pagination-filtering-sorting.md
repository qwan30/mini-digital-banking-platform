# Pagination, Filtering, Sorting

    > Project: {{PROJECT_NAME}}  
    > Version: {{VERSION}}  
    > Owner: {{OWNER}}  
    > Last updated: {{DATE}}  
    > Status: Draft / In Review / Approved


## Pagination
### Request
```http
GET /resources?page=1&pageSize=20
```

### Response Metadata
```json
{
  "data": [],
  "meta": {
    "page": 1,
    "pageSize": 20,
    "totalItems": 100,
    "totalPages": 5
  }
}
```

## Filtering
Use query parameters for simple filters.

```http
GET /resources?status=OPEN&category=design
```

## Sorting
```http
GET /resources?sortBy=createdAt&sortOrder=desc
```

## Search
```http
GET /resources?q=keyword
```


    ---

    ## Change Log
    | Version | Date | Author | Change |
    |---|---|---|---|
    | 0.1 | {{DATE}} | {{AUTHOR}} | Initial draft |
