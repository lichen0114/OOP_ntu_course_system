# 112-2 物件導向程式設計 自選題

## 一、組員

| 系級 | 學號 | 姓名 |
| --- | --- | --- |
| 請填寫 | 請填寫 | 請填寫 |
| 請填寫 | 請填寫 | 請填寫 |
| 請填寫 | 請填寫 | 請填寫 |

## 二、主題

**臺大 AI 課程規劃系統 / NTU AI Course Planner**

本專案是一套協助臺大學生進行四年八學期課程安排的網頁系統。使用者可以搜尋課程、加入願望清單、設定排課偏好，並透過 Gemini 產生初步課表。後端會以 Java 服務驗證 AI 產生或使用者調整後的課表，檢查擋修、學期開課、時間衝堂、學分上限、交換學期、必修與通識向度等規則，最後由前端呈現課表與畢業進度。

## 三、系統架構及功能簡介

### 3.1 系統架構

系統採用前後端分離架構：

| 層級 | 技術 | 責任 |
| --- | --- | --- |
| 前端 | Next.js App Router、React、TypeScript、Tailwind CSS | 提供課程搜尋、偏好設定、八學期課表、畢業進度與驗證訊息介面。 |
| 後端 | Java 21、Spring Boot、Spring Web、Spring Data JPA | 提供 REST API，處理課程資料、學生資料、願望清單、偏好設定、AI 排課、課表移動與驗證。 |
| 資料庫 | PostgreSQL | 儲存種子課程、課程時間、先修、學生資料、已修課程、願望清單、偏好與課表資料。 |
| AI 服務 | Gemini REST API | 根據課程清單、學生偏好與使用者備註產生八學期課程代碼配置。 |

### 3.2 主要功能

| 功能 | 說明 |
| --- | --- |
| 課程搜尋 | 使用者可依課程代碼、課程名稱與課程類別搜尋種子課程資料。 |
| 願望清單 | 可將有興趣的課程加入或移出 mock student `id=1` 的 wishlist。 |
| 偏好設定 | 可設定偏好上課起訖時間、是否避免週五上課、每學期最高學分。 |
| AI 八學期排課 | 後端將未封鎖課程、學生偏好與備註送至 Gemini，要求回傳 Year 1 到 Year 4、Fall/Spring 的 JSON 課程配置。 |
| Java 課表驗證 | 後端對課表進行 deterministic validation，避免只信任 AI 結果。 |
| 課程移動 | 使用者可在課表板上將課程往前或往後移動，後端重新 hydrate 與驗證。 |
| 畢業進度 | 顯示已修學分、願望清單學分、必修完成狀態與缺少的通識向度。 |

### 3.3 課表驗證規則

後端 `ScheduleValidationService` 會檢查下列規則：

| 規則 | 檢查內容 |
| --- | --- |
| 學生存在 | 若未提供 student id，預設使用 `id=1`；若學生不存在則回傳錯誤。 |
| 交換學期 | 種子學生 Year 3 Spring 被標示為交換學期，不允許安排本地 NTU 課程。 |
| 未知課程 | 課程代碼不存在於 catalog 時列為錯誤。 |
| 封鎖課程 | `blocked=true` 的課程不可被排入課表。 |
| 開課學期 | Fall-only 課程不可排在 Spring，Spring-only 課程不可排在 Fall。 |
| 先修課程 | 先修課必須已修或安排在更早學期，同學期不算滿足先修。 |
| 學分限制 | 每學期不得超過學生與偏好設定中的較小學分上限；低於最低學分會產生警告。 |
| 時間衝堂 | 同學期同日課程時間重疊時列為錯誤。 |
| 必修課程 | 尚未完成或排入計畫的必修課會列入警告。 |
| 通識向度 | 尚未完成或排入計畫的通識向度會列入警告。 |

## 四、使用到的套件

| 分類 | 套件 / 工具 | 用途 |
| --- | --- | --- |
| Java Runtime | Java 21 | 後端執行環境。 |
| Backend Framework | Spring Boot 3.4.5 | 後端主框架與應用啟動。 |
| Web API | Spring Web | REST controller 與 HTTP API。 |
| ORM | Spring Data JPA | JPA entity、repository 與資料庫存取。 |
| Validation | Spring Validation | DTO 與請求資料驗證基礎。 |
| Database Driver | PostgreSQL JDBC | 連接本機 PostgreSQL。 |
| Test Database | H2 | 後端測試使用的記憶體資料庫。 |
| Frontend Framework | Next.js 15.5.19 | App Router 前端應用。 |
| UI Library | React 19.1.0 | 前端互動元件。 |
| Language | TypeScript | 前端型別檢查與 DTO 型別定義。 |
| Styling | Tailwind CSS | 前端樣式與 layout。 |
| Icons | lucide-react | 前端圖示。 |
| Build Tool | Maven | Java 專案建置與測試。 |
| Local Infrastructure | Docker Compose | 啟動本機 PostgreSQL。 |
| AI Integration | Gemini REST API | 產生八學期課程安排。 |

## 五、流程圖

```mermaid
flowchart TD
    U[使用者] --> FE[Next.js Frontend]
    FE --> C1[CourseController]
    FE --> C2[PreferenceController]
    FE --> C3[WishlistController]
    FE --> C4[PlanController]
    FE --> C5[GraduationProgressController]

    C1 --> S1[CourseService]
    C2 --> S2[PreferenceService]
    C3 --> S3[WishlistService]
    C5 --> S4[GraduationProgressService]
    C4 --> S5[SchedulePlannerService]

    S1 --> DB[(PostgreSQL)]
    S2 --> DB
    S3 --> DB
    S4 --> DB
    S5 --> DB
    S5 --> AI[Gemini REST API]
    AI --> S5
    S5 --> V[ScheduleValidationService]
    V --> DB
    V --> S5
    S5 --> FE
    S1 --> FE
    S2 --> FE
    S3 --> FE
    S4 --> FE
    FE --> UI[課程搜尋 / 偏好設定 / 八學期課表 / 畢業進度]
```

## 六、Package 規劃

### 6.1 Backend Package

```text
backend/src/main/java/com/ntu/planner/
  NtuCoursePlannerApplication.java
  config/
    CorsConfig.java
  controller/
    CourseController.java
    GraduationProgressController.java
    PlanController.java
    PreferenceController.java
    WishlistController.java
  dto/
    CourseDto.java
    GeneratePlanRequestDto.java
    GraduationProgressDto.java
    MoveCourseRequestDto.java
    PlanResponseDto.java
    PreferenceDto.java
    ScheduleDto.java
    SemesterPlanDto.java
    SemesterRefDto.java
    TimeSlotDto.java
    ValidationResultDto.java
  entity/
    Course.java
    Preference.java
    SemesterPlan.java
    StudentProfile.java
    TimeSlot.java
  enums/
    CourseCategory.java
    GeneralEducationDimension.java
    SemesterOffered.java
    Term.java
  exception/
    ApiException.java
    GlobalExceptionHandler.java
  repository/
    CourseRepository.java
    PreferenceRepository.java
    SemesterPlanRepository.java
    StudentProfileRepository.java
  service/
    AiScheduleService.java
    CourseMapper.java
    CourseService.java
    GeminiScheduleService.java
    GraduationProgressService.java
    PreferenceService.java
    SchedulePlannerService.java
    ScheduleValidationService.java
    WishlistService.java
```

### 6.2 Frontend Route 與 Component

```text
frontend/src/
  app/
    layout.tsx
    page.tsx
    courses/page.tsx
    preferences/page.tsx
    plan/page.tsx
    globals.css
  components/
    AppShell.tsx
    CourseSearch.tsx
    PlanBoard.tsx
    PreferencesForm.tsx
    ProgressPanel.tsx
    StatusBadge.tsx
  lib/
    api.ts
    types.ts
```

| 前端模組 | 說明 |
| --- | --- |
| `app/page.tsx` | 系統首頁與主要工具入口。 |
| `app/courses/page.tsx` | 課程搜尋與願望清單操作頁。 |
| `app/preferences/page.tsx` | 排課偏好設定頁。 |
| `app/plan/page.tsx` | 八學期課表產生、驗證與課程移動頁。 |
| `components/AppShell.tsx` | 共用導覽與 API 狀態。 |
| `components/CourseSearch.tsx` | 課程搜尋、類別篩選、加入/移除 wishlist。 |
| `components/PlanBoard.tsx` | 課表產生、顯示、驗證、移動課程。 |
| `components/ProgressPanel.tsx` | 畢業進度與驗證結果摘要。 |
| `lib/api.ts` | 前端 API client。 |
| `lib/types.ts` | 與後端 DTO 對應的 TypeScript 型別。 |

## 七、資料庫設計

本專案使用 Spring Data JPA 建立資料表，開發環境由 `data.sql` 載入種子資料。主要應用資料表如下：

| 資料表 | 對應 Entity / 欄位來源 | 說明 |
| --- | --- | --- |
| `course` | `Course` | 課程主資料，包含課程代碼、名稱、類別、通識向度、學分、開課學期、描述、是否封鎖與封鎖原因。 |
| `time_slot` | `TimeSlot` | 課程上課時間，透過 `course_id` 關聯至 `course`，包含星期、開始時間與結束時間。 |
| `course_prerequisites` | `Course.prerequisiteCodes` | 課程先修代碼集合，透過 `course_id` 關聯至 `course`。 |
| `student_profile` | `StudentProfile` | 學生主資料，包含姓名、系所、入學年、交換學期、每學期最低與最高學分。 |
| `student_completed_courses` | `StudentProfile.completedCourses` | 學生已修課程代碼集合，透過 `student_id` 關聯至 `student_profile`。 |
| `student_wishlist` | `StudentProfile.wishlist` | 學生願望清單課程代碼集合，透過 `student_id` 關聯至 `student_profile`。 |
| `preference` | `Preference` | 學生排課偏好，包含偏好上課起訖時間、避免週五與每學期最高學分。 |
| `semester_plan` | `SemesterPlan` | 持久化課表主資料，包含學生 id、年級、學期與總學分。 |
| `semester_plan_course_codes` | `SemesterPlan.courseCodes` | 課表中的課程代碼集合，透過 `semester_plan_id` 關聯至 `semester_plan`。 |

### 7.1 主要關聯

| 關聯 | 型態 | 說明 |
| --- | --- | --- |
| `course` -> `time_slot` | One-to-Many | 一門課可有多個上課時間。 |
| `course` -> `course_prerequisites` | Element Collection | 一門課可有多個先修課程代碼。 |
| `student_profile` -> `student_completed_courses` | Element Collection | 一位學生可有多筆已修課程代碼。 |
| `student_profile` -> `student_wishlist` | Element Collection | 一位學生可有多筆 wishlist 課程代碼。 |
| `student_profile` -> `preference` | One-to-One | 一位學生對應一組排課偏好。 |
| `semester_plan` -> `semester_plan_course_codes` | Element Collection | 一筆學期計畫可包含多個課程代碼。 |

## 八、APP / GUI 介面截圖

### 首頁與主要功能入口

![NTU AI Course Planner 首頁](../output/playwright/home.png)

## 九、分工表

| 組員 | 主要負責項目 | 比例 |
| --- | --- | --- |
| A | 後端 API、JPA entity、資料庫 seed、Java validation | 34% |
| B | 前端頁面、課程搜尋、偏好設定、課表與進度 UI | 33% |
| C | Gemini 整合、測試、文件、Demo 與報告整理 | 33% |

## 十、其他說明

| 項目 | 說明 |
| --- | --- |
| MVP 使用者假設 | 系統目前使用種子資料中的 mock student `id=1`，尚未實作登入與多使用者選擇。 |
| 課程資料來源 | 課程 catalog、先修、時間、已修、wishlist 與 preference 皆由本機 seed data 建立。 |
| AI 金鑰需求 | `GEMINI_API_KEY` 只在呼叫 AI 排課功能時需要；課程搜尋、wishlist、偏好、空白課表、驗證與進度查詢可在沒有金鑰時使用。 |
| 驗證信任邊界 | Gemini 只負責提出初步排課建議，後端 Java validation 才是課表能否成立的判斷來源。 |
| 開發資料庫 | 本機開發使用 PostgreSQL，`ddl-auto: create` 會在啟動時重建 schema。 |
| 測試資料庫 | 後端測試使用 H2 與 `test` profile。 |

