# Global Layout Enhancement Design

Date: 2026-03-30

## Overview

Enhance the global layout components (sidebar menu, tab bar, header) in the web-admin frontend with new functional features: sidebar search, tab enhancements (drag, pin, double-click close), notification center, and fullscreen mode.

## Current State

The existing `Layout.vue` (~1100 lines) contains:
- **Sidebar**: Dark background (#1B2A4A), collapsible (220px/56px), menu items from router config
- **Header**: 44px height, breadcrumb + tab bar + user actions
- **Tab system**: Basic tabs in `stores/tabs.ts`, close/context menu support
- **Right actions**: Theme toggle, language switcher, user dropdown

## Design

### 1. Sidebar Menu Search

**Location**: Below the logo area, above menu items
- Semi-transparent search input (#ffffff15 background, #ffffff25 border)
- Search icon (Lucide `search`) + placeholder text
- Filters menu items by title as user types
- Shows matching items with highlighted text
- Empty state: "No matching menu items"
- Auto-clears on route change
- Collapsed state: search hidden, replaced by a search icon button that opens a popover

**Implementation**:
- Add search ref in Layout.vue
- Computed `filteredMenuItems` that filters `menuItems` by search text
- Use `useI18n().t()` to match against translated titles

### 2. Tab Bar Enhancement

#### 2a. Drag & Drop Sorting
- Use `vuedraggable` (or `sortablejs`) package
- Tab items become draggable, visual feedback during drag (opacity, shadow)
- Pinned tabs always stay left, cannot be dragged past pinned section
- Persist tab order in `tabsStore`

#### 2b. Pin / Unpin Tabs
- Right-click menu adds "Pin Tab" / "Unpin Tab" option
- Pinned tabs show a pin icon (Lucide `pin`), no close button
- Pinned tabs have distinct visual: smaller, icon-focused style
- Dashboard (Home) is pinned by default and cannot be unpinned
- Store `pinned` boolean in `TabItem`

#### 2c. Double-click Close
- Double-click on a tab closes it (if closable)
- Pinned tabs ignore double-click
- Uses `@dblclick` event on tab items

#### 2d. Middle-click & Right-click Enhancement
- Middle-click (mouse button 2) closes tab
- Right-click context menu already exists, enhance with:
  - Pin/Unpin Tab
  - Close Tab
  - Close Other Tabs
  - Close Tabs to the Right
  - Close Tabs to the Left (new)
  - Refresh Current Tab

**TabItem type update**:
```typescript
interface TabItem {
  path: string
  title: string
  icon?: string
  closable: boolean
  pinned: boolean  // NEW
}
```

### 3. Header Notification Center

**Location**: Bell icon in header right section, between breadcrumb area and theme toggle

#### 3a. Notification Bell Button
- Lucide `bell` icon
- Red dot badge (8px) when unread notifications exist
- Badge shows count number when > 9 shows "9+"
- Click toggles notification popover

#### 3b. Notification Popover
- `el-popover` triggered by click on bell button
- Width: 380px, max-height: 480px
- **Header**: "Notifications" title + "Mark all read" action
- **Filter tabs**: All (default) | Unread (with count badge) | System
  - Pill-style tabs, active = blue fill, inactive = outline
- **Notification list**: Scrollable, each item shows:
  - Unread indicator: 8px blue dot (left)
  - Title (bold for unread)
  - Description (truncated)
  - Timestamp (relative: "5 min ago", "Yesterday")
  - Unread items have light blue background (#EFF6FF)
- **Footer**: "View All Notifications" link → navigates to notification page
- Empty state: Icon + "No notifications"

#### 3c. Data Source
- Uses existing `notification` service (`frontend/web-admin/src/services/notification.ts`)
- API: `GET /api/support/notifications` with pagination
- WebSocket or polling for real-time updates (future enhancement)
- Store notifications in a new `stores/notification.ts` Pinia store

### 4. Fullscreen Mode

**Location**: Fullscreen icon button in header right section

- Lucide `maximize` icon (enter) / `minimize` icon (exit)
- Uses browser Fullscreen API: `document.documentElement.requestFullscreen()` / `document.exitFullscreen()`
- Toggle state tracked in a ref
- Listen to `fullscreenchange` event to sync state
- Icon changes based on fullscreen state
- Tooltip: "Enter Fullscreen" / "Exit Fullscreen"

## File Changes

### New Files
| File | Purpose |
|------|---------|
| `stores/notification.ts` | Notification Pinia store |
| `services/notification.ts` | Notification API service (if not exists) |

### Modified Files
| File | Changes |
|------|---------|
| `views/Layout.vue` | Add sidebar search, notification bell, fullscreen button, tab enhancements |
| `stores/tabs.ts` | Add `pinned` field, pin/unpin methods, drag reorder |
| `router/index.ts` | No changes needed |

### New Dependencies
| Package | Purpose | Size |
|---------|---------|------|
| `vuedraggable` | Tab drag & drop | ~30KB |
| `sortablejs` | (alternative) drag & drop | ~40KB |

## Visual Reference

See pencil design file: `pencil-new.pen` (3 frames at y=6533)
- Frame 1: Expanded sidebar with search + full header
- Frame 2: Collapsed sidebar state
- Frame 3: Notification popover detail

## Implementation Order

1. **Tab enhancements** (pin, double-click, middle-click, context menu) — extends existing code
2. **Tab drag & drop** — add vuedraggable dependency
3. **Sidebar search** — new UI in existing sidebar
4. **Fullscreen mode** — simple, isolated feature
5. **Notification center** — new store + service + UI component

## Risks & Mitigations

| Risk | Mitigation |
|------|-----------|
| Layout.vue grows too large | Extract NotificationBell, SidebarSearch as sub-components |
| Drag lib conflicts with keep-alive | Test thoroughly, use key-based rendering |
| Notification API not ready | Use mock data with service fallback pattern |
| Fullscreen API browser support | Feature detect before showing button |
