# 학습자료 순서 변경 기능 - 프론트엔드 가이드

## 📋 개요

관리자가 학습자료 목록의 순서를 드래그 앤 드롭으로 변경할 수 있는 기능이 추가되었습니다.

**배포 완료**: 2026-01-19
**API 서버**: https://api.nallijaku.com

---

## 🔄 변경 사항

### 1. 응답 데이터 변경

기존 학습자료 목록 조회 API의 응답에 **`displayOrder`** 필드가 추가되었습니다.

#### GET /api/resources

**응답 예시**:
```json
{
  "success": true,
  "message": "학습자료 목록 조회 성공",
  "data": [
    {
      "id": 17,
      "title": "Module 1. 기업가 정신 및 창업 기초",
      "subtitle": "창업의 기초를 다지는 첫걸음",
      "description": "...",
      "instructor": "김창업",
      "duration": "4주",
      "level": "초급",
      "price": 50000,
      "image": "/uploads/startup1.jpg",
      "category": "STARTUP",
      "displayOrder": 1,  // ✨ 새로 추가된 필드
      "createdAt": "2025-01-15T10:00:00",
      "updatedAt": "2025-01-19T13:55:00"
    },
    {
      "id": 18,
      "title": "Module 2. 문제의 발견과 아이디어 창발",
      "displayOrder": 2,  // ✨ 새로 추가된 필드
      ...
    }
  ]
}
```

### 2. 새로운 API 추가

#### PATCH /api/resources/reorder

학습자료의 순서를 변경하는 API입니다.

**권한**: ADMIN만 사용 가능
**헤더**: `Authorization: Bearer {admin_token}`

**요청 Body**:
```json
{
  "orders": [
    { "id": 18, "order": 1 },
    { "id": 17, "order": 2 },
    { "id": 19, "order": 3 }
  ]
}
```

**응답**:
```json
{
  "success": true,
  "message": "학습자료 순서가 변경되었습니다.",
  "data": null
}
```

**에러 응답**:
```json
{
  "success": false,
  "message": "학습자료를 찾을 수 없습니다: 999",
  "data": null
}
```

---

## 💻 프론트엔드 구현 가이드

### 1. 기존 코드 수정

#### TypeScript 타입 정의 업데이트

```typescript
// types/learning-material.ts
export interface LearningMaterial {
  id: number;
  title: string;
  subtitle?: string;
  description: string;
  instructor: string;
  duration: string;
  level: string;
  price: number;
  image: string;
  category: string;
  displayOrder: number;  // ✨ 추가
  createdAt: string;
  updatedAt: string;
}
```

#### 목록 정렬

기존에 `createdAt`으로 정렬하던 부분을 `displayOrder`로 변경:

```typescript
// Before
const sortedMaterials = materials.sort((a, b) => 
  new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
);

// After
const sortedMaterials = materials.sort((a, b) => 
  a.displayOrder - b.displayOrder
);
```

### 2. 드래그 앤 드롭 구현 (관리자 페이지)

#### 추천 라이브러리

- **@dnd-kit/core** (추천): 현대적이고 접근성 좋음
- **react-beautiful-dnd**: 사용하기 쉬움
- **react-dnd**: 유연하지만 복잡함

#### 예시: @dnd-kit/core 사용

```bash
npm install @dnd-kit/core @dnd-kit/sortable @dnd-kit/utilities
```

```tsx
// components/admin/LearningMaterialList.tsx
import { useState } from 'react';
import {
  DndContext,
  closestCenter,
  KeyboardSensor,
  PointerSensor,
  useSensor,
  useSensors,
} from '@dnd-kit/core';
import {
  arrayMove,
  SortableContext,
  sortableKeyboardCoordinates,
  verticalListSortingStrategy,
} from '@dnd-kit/sortable';
import { useSortable } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';

// 개별 아이템 컴포넌트
function SortableItem({ material }: { material: LearningMaterial }) {
  const {
    attributes,
    listeners,
    setNodeRef,
    transform,
    transition,
  } = useSortable({ id: material.id });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
  };

  return (
    <div ref={setNodeRef} style={style} {...attributes} {...listeners}>
      <div className="border p-4 mb-2 bg-white rounded cursor-move hover:bg-gray-50">
        <div className="flex items-center gap-4">
          <span className="text-gray-400">☰</span>
          <span className="font-bold">{material.displayOrder}</span>
          <span>{material.title}</span>
        </div>
      </div>
    </div>
  );
}

// 메인 리스트 컴포넌트
export default function LearningMaterialList() {
  const [materials, setMaterials] = useState<LearningMaterial[]>([]);
  const [isSaving, setIsSaving] = useState(false);

  const sensors = useSensors(
    useSensor(PointerSensor),
    useSensor(KeyboardSensor, {
      coordinateGetter: sortableKeyboardCoordinates,
    })
  );

  // 드래그 종료 핸들러
  const handleDragEnd = (event: any) => {
    const { active, over } = event;

    if (active.id !== over.id) {
      setMaterials((items) => {
        const oldIndex = items.findIndex((item) => item.id === active.id);
        const newIndex = items.findIndex((item) => item.id === over.id);
        return arrayMove(items, oldIndex, newIndex);
      });
    }
  };

  // 순서 저장
  const handleSaveOrder = async () => {
    setIsSaving(true);
    try {
      const orders = materials.map((material, index) => ({
        id: material.id,
        order: index + 1,
      }));

      const response = await fetch('https://api.nallijaku.com/api/resources/reorder', {
        method: 'PATCH',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('adminToken')}`,
        },
        body: JSON.stringify({ orders }),
      });

      const result = await response.json();

      if (result.success) {
        alert('순서가 저장되었습니다!');
        // 목록 새로고침
        fetchMaterials();
      } else {
        alert('저장 실패: ' + result.message);
      }
    } catch (error) {
      console.error('순서 저장 에러:', error);
      alert('순서 저장 중 오류가 발생했습니다.');
    } finally {
      setIsSaving(false);
    }
  };

  return (
    <div className="p-6">
      <div className="flex justify-between items-center mb-4">
        <h2 className="text-2xl font-bold">학습자료 순서 관리</h2>
        <button
          onClick={handleSaveOrder}
          disabled={isSaving}
          className="bg-blue-500 text-white px-4 py-2 rounded hover:bg-blue-600 disabled:bg-gray-400"
        >
          {isSaving ? '저장 중...' : '순서 저장'}
        </button>
      </div>

      <DndContext
        sensors={sensors}
        collisionDetection={closestCenter}
        onDragEnd={handleDragEnd}
      >
        <SortableContext
          items={materials.map(m => m.id)}
          strategy={verticalListSortingStrategy}
        >
          {materials.map((material) => (
            <SortableItem key={material.id} material={material} />
          ))}
        </SortableContext>
      </DndContext>
    </div>
  );
}
```

### 3. 간단한 구현 (라이브러리 없이)

```tsx
// 간단한 위/아래 버튼 방식
function SimpleMaterialList() {
  const [materials, setMaterials] = useState<LearningMaterial[]>([]);

  const moveUp = (index: number) => {
    if (index === 0) return;
    const newMaterials = [...materials];
    [newMaterials[index - 1], newMaterials[index]] = 
      [newMaterials[index], newMaterials[index - 1]];
    setMaterials(newMaterials);
  };

  const moveDown = (index: number) => {
    if (index === materials.length - 1) return;
    const newMaterials = [...materials];
    [newMaterials[index], newMaterials[index + 1]] = 
      [newMaterials[index + 1], newMaterials[index]];
    setMaterials(newMaterials);
  };

  return (
    <div>
      {materials.map((material, index) => (
        <div key={material.id} className="flex items-center gap-2 p-4 border mb-2">
          <span className="font-bold">{material.displayOrder}</span>
          <span className="flex-1">{material.title}</span>
          <button onClick={() => moveUp(index)} disabled={index === 0}>
            ↑
          </button>
          <button onClick={() => moveDown(index)} disabled={index === materials.length - 1}>
            ↓
          </button>
        </div>
      ))}
      <button onClick={handleSaveOrder}>순서 저장</button>
    </div>
  );
}
```

---

## 🧪 테스트 방법

### 1. 목록 조회 테스트

```bash
curl https://api.nallijaku.com/api/resources
```

`displayOrder` 필드가 포함되어 있는지 확인

### 2. 순서 변경 테스트 (Postman)

```
PATCH https://api.nallijaku.com/api/resources/reorder
Authorization: Bearer {admin_token}
Content-Type: application/json

Body:
{
  "orders": [
    { "id": 18, "order": 1 },
    { "id": 17, "order": 2 }
  ]
}
```

### 3. 변경 확인

다시 목록 조회해서 순서가 바뀌었는지 확인

---

## ⚠️ 주의사항

1. **권한 확인**: 순서 변경 API는 ADMIN 권한이 필요합니다
2. **에러 처리**: 존재하지 않는 ID를 보내면 404 에러가 발생합니다
3. **낙관적 업데이트**: UI에서 먼저 순서를 바꾸고, 저장 실패 시 롤백하는 방식 권장
4. **중복 방지**: 저장 버튼 연타 방지 처리 필요

---

## 📞 문의

백엔드 관련 문의사항이 있으면 알려주세요!

**배포 완료일**: 2026-01-19
**API 문서**: `backend/docs/learning-material-reorder-api.md`
