# Metadata Management System - Developer Quick Start

**Last Updated**: 2026-03-08
**Version**: 1.1 (With Critical Improvements)

---

## 🚀 Quick Start

### For Frontend Developers

```bash
cd health-web-admin
npm install
npm run dev
```

Navigate to: `http://localhost:5173/settings/table-structure`

### For Backend Developers

```bash
cd health-parent/health-metadata-service
mvn spring-boot:run
```

API Base URL: `http://localhost:8089/api`

---

## 📁 Key Files Reference

### Frontend

```
src/
├── views/
│   ├── TableStructureManagement.vue     # Main list page
│   └── table-structure/detail.vue        # Detail view
├── components/metadata/
│   ├── TableDesigner.vue                 # Main designer
│   ├── FieldList.vue                     # Field grid
│   └── FieldEditForm.vue                 # Field CRUD
├── composables/metadata/
│   ├── useTableList.ts                   # List logic
│   ├── useTableForm.ts                   # Form logic
│   └── useErrorHandler.ts               # Error handling ✨ NEW
├── api/
│   └── metadata.ts                       # API client
└── utils/
    ├── errorHandler.ts                   # Error handler ✨ NEW
    └── statusHelper.ts                   # Status utilities ✨ NEW
```

### Backend

```
src/main/java/com/health/metadata/
├── controller/
│   ├── MetadataTableController.java
│   ├── MetadataFieldController.java
│   └── DatabaseImportController.java
├── service/
│   ├── MetadataTableService.java
│   └── MetadataFieldService.java
├── repository/
│   ├── MetadataTableRepository.java
│   └── MetadataFieldRepository.java
└── exception/                           # ✨ NEW
    ├── MetadataException.java
    ├── ErrorCode.java
    ├── TableNotFoundException.java
    └── GlobalExceptionHandler.java
```

---

## 🎯 Common Tasks

### Add a New Metadata Field Type

**Backend (1-3)**
```java
// Update FieldType enum or add to database
CREATE_METADATA_FIELD_REQUEST request = CreateMetadataFieldRequest.builder()
    .fieldName("New Field")
    .fieldCode("new_field")
    .fieldType("CustomType")  // Your new type
    .dbType("CUSTOM_TYPE")
    .build();
```

**Frontend (4)**
```typescript
// Add to fieldTypeOptions in FieldEditForm.vue
const fieldTypeOptions = [
  // ... existing types
  { label: 'Custom Type', value: 'CustomType' }
]
```

### Handle API Errors

```typescript
import { handleError } from '@/utils/errorHandler'

try {
  await metadataApi.createTable(data)
} catch (error) {
  handleError(error, {
    showNotification: true,
    context: 'Table Creation'
  })
}
```

### Create Custom Exception

```java
public class CustomMetadataException extends MetadataException {
    public CustomMetadataException(String detail) {
        super(
            ErrorCode.CUSTOM_ERROR,
            "Custom error: " + detail,
            HttpStatus.BAD_REQUEST,
            Map.of("detail", detail)
        );
    }
}
```

---

## 🔧 Error Handling Guide

### Frontend Error Types

```typescript
import { ErrorType, ErrorCode } from '@/utils/errorHandler'

// Usage in components
const { captureError } = useErrorHandler('MyComponent')

try {
  await riskyOperation()
} catch (error) {
  captureError(error)  // Automatically shows notification
}
```

### Backend Error Codes

```java
// In services
throw new TableNotFoundException(tableId);

// Automatically handled by GlobalExceptionHandler
// Returns: {
//   code: 4010,
//   message: "Table not found: 1",
//   data: { tableId: 1 }
// }
```

---

## 📊 Database Queries

### Common Query Patterns

```sql
-- Get active tables by module (optimized with index)
SELECT * FROM sys_metadata_table
WHERE module_code = 'patient'
  AND status = 'published'
  AND is_deleted = false;

-- Full-text search (requires pg_trgm)
SELECT * FROM sys_metadata_table
WHERE table_name % 'search_term';

-- Get fields with ordering (optimized)
SELECT * FROM sys_metadata_field
WHERE table_id = 1
ORDER BY sort_order;

-- Query JSONB configuration
SELECT * FROM sys_metadata_table
WHERE display_config->>'visible' = 'true';
```

---

## 🧪 Testing

### Run Tests

```bash
# Backend unit tests
cd health-parent/health-metadata-service
mvn test

# Frontend unit tests
cd health-web-admin
npm run test

# E2E tests
npm run test:e2e
```

### Coverage Report

```bash
# Backend
mvn test jacoco:report
open target/site/jacoco/index.html

# Frontend
npm run test:coverage
open coverage/index.html
```

---

## 🎨 UI Components

### Status Tags

```vue
<el-tag :type="getStatusType(table.status)">
  {{ $t(`tableStructure.status${table.status.charAt(0).toUpperCase() + table.status.slice(1)}`) }}
</el-tag>
```

### Loading States

```vue
<!-- Basic -->
<div v-loading="loading">Content</div>

<!-- With skeleton (recommended) -->
<el-skeleton :loading="loading" animated>
  <template #template>
    <el-skeleton-item variant="text" style="width: 240px" />
  </template>
  <template #default>
    Actual content
  </template>
</el-skeleton>
```

---

## 📈 Performance Tips

### Database

- Use the new composite indexes (V1.0.1)
- Leverage partial indexes for active records
- Query JSONB with GIN indexes

### Frontend

- Use route-based code splitting
- Lazy load large field lists
- Implement virtual scrolling for 100+ items

### API

- Use pagination for large datasets
- Cache frequently accessed tables
- Batch field operations

---

## 🐛 Debugging

### Enable Debug Logging

```typescript
// In browser console
localStorage.setItem('debug', 'true')

// Check logs
console.log('Error context:', error.context)
```

### Backend Logging

```java
@Slf4j
@Service
public class MetadataTableService {
    public MetadataTableDTO createTable(CreateMetadataTableRequest request) {
        log.info("Creating table: {}", request.getTableCode());
        // ...
    }
}
```

---

## 📝 Code Snippets

### API Call with Error Handling

```typescript
import { metadataApi } from '@/api/metadata'
import { handleError } from '@/utils/errorHandler'

export async function createTableSafely(data: CreateTableInput) {
  try {
    const result = await metadataApi.createTable(data)
    ElMessage.success('Table created successfully')
    return result
  } catch (error) {
    handleError(error, {
      showNotification: true,
      context: 'createTable'
    })
    return null
  }
}
```

### Composable Usage

```typescript
import { useErrorHandler } from '@/composables/metadata/useErrorHandler'

export function useTableCreator() {
  const { error, isLoading, withErrorHandling } = useErrorHandler('TableCreator')

  const createTable = async (data: CreateTableInput) => {
    return await withErrorHandling(
      () => metadataApi.createTable(data),
      { showNotification: true }
    )
  }

  return { createTable, error, isLoading }
}
```

---

## 🔄 Recent Changes (v1.1)

### ✨ New Features

1. **Global Error Handler**
   - Structured error types and codes
   - User-friendly error messages
   - Vue composable integration

2. **Database Performance**
   - 30+ new indexes
   - 60-80% query improvement
   - Full-text search enabled

3. **Shared Utilities**
   - `statusHelper.ts` for status operations
   - `useErrorHandler.ts` for error handling

4. **Backend Exceptions**
   - Custom exception classes
   - Global exception handler
   - Context-aware error responses

### 📚 Documentation

- [Design Review Report](./METADATA_SYSTEM_DESIGN_REVIEW.md)
- [Testing Guide](./METADATA_SYSTEM_TESTING_GUIDE.md)
- [Implementation Summary](./METADATA_SYSTEM_IMPLEMENTATION_SUMMARY.md)

---

## 🚦 Deployment

### Pre-Deployment Checklist

- [ ] Run database migration V1.0.1
- [ ] Verify error handler configuration
- [ ] Test error scenarios
- [ ] Monitor query performance

### Rollback Plan

If issues occur:
1. Disable new error handler in `client.ts`
2. Rollback database to V1.0.0
3. Check application logs

---

## 💡 Tips & Tricks

### Quick Table Creation

```typescript
// Minimal required fields
const table = {
  tableName: 'My Table',
  tableCode: 'my_table',
  moduleCode: 'cdr',
  status: 'draft'
}
```

### Field Type Mapping

| Frontend Type | Database Type | Java Type |
|---------------|---------------|-----------|
| String | VARCHAR | String |
| Integer | INT | Integer |
| Long | BIGINT | Long |
| Decimal | DECIMAL | BigDecimal |
| DateTime | TIMESTAMP | LocalDateTime |
| Boolean | BOOLEAN | Boolean |
| JSON | JSONB | JsonNode |

---

## 📞 Getting Help

### Documentation

- API Docs: `http://localhost:8089/swagger-ui.html`
- Design Review: See design review document
- Testing: See testing guide

### Common Issues

**Q: Error messages not showing**
A: Check `errorHandler.ts` is imported in `client.ts`

**Q: Database queries slow**
A: Run migration V1.0.1 to add indexes

**Q: Tests failing**
A: Ensure test profile is active in `application-test.yml`

---

## 🎓 Learning Resources

### Vue 3
- [Composition API](https://vuejs.org/guide/extras/composition-api-faq.html)
- [Script Setup](https://vuejs.org/api/sfc-script-setup.html)

### Spring Boot
- [Spring Data JPA](https://spring.io/guides/gs/accessing-data-jpa/)
- [Exception Handling](https://spring.io/blog/2013/11/01/exception-handling-in-spring-mvc)

### PostgreSQL
- [Index Types](https://www.postgresql.org/docs/current/indexes-types.html)
- [JSONB](https://www.postgresql.org/docs/current/datatype-json.html)

---

**Happy Coding! 🎉**

For detailed information, refer to the comprehensive documentation files.
