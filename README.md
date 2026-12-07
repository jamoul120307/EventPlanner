# EventPlanner - חלק ד׳, קבוצה 7

אב־טיפוס ב־Java Swing, עם שרת OCSF ומסד נתונים MySQL. המערכת מציגה שישה ספקים ומאפשרת לבחור ספק, לערוך את פרטי הקשר שלו, לשלוח עדכון לשרת ולהציג את הרשימה המעודכנת.

## הפעלה

1. פתחו את התיקייה ב־File Explorer ולחצו פעמיים על `Start EventPlanner.cmd`.
2. בחלון הלקוח לחצו **התחברות**. ברירת המחדל היא `127.0.0.1`, יציאה `5555`.
3. בחרו ספק בטבלה, ערכו איש קשר, טלפון, דוא״ל או כתובת ולחצו **שמירת פרטי קשר**.
4. לחצו **רענון רשימה** כדי לטעון מחדש את הנתונים מהשרת.
5. בסיום סגרו את הלקוח והפעילו `Stop EventPlanner.cmd`.

נתוני הספקים פיקטיביים ונשמרים בין הפעלות. שינוי ספק או רענון הרשימה מחליפים את תוכן הטופס, ולכן יש לשמור לפני מעבר לספק אחר.

## דרישות

JDK 17 ומעלה. Maven נדרש לבנייה אם `target/EventPlanner.jar` אינו קיים. הסקריפטים מזהים גם את ה־JDK הכלול בהתקנת IntelliJ תחת תיקיית Programs המקומית. בהפעלה הראשונה יורדת חבילת MySQL רשמית, אם אינה קיימת כבר ב־`tools`. הבנייה הראשונה דורשת אינטרנט להורדת תלויות Maven.

המסד המקומי פועל ביציאה `3307`. הנתונים נמצאים ב־`.runtime/mysql-data`. הגדרות החיבור נמצאות ב־`config/database.properties`, ונוצרות אוטומטית עם סיסמאות מקומיות אקראיות. אין להעלות סיסמאות או קובצי מסד ל־GitHub. אלו מוחרגים ב־`.gitignore`.

## קוד

פתחו את `pom.xml` ב־IntelliJ כפרויקט Maven. קוד Java נמצא ב־`src/main/java/eventplanner`:

- `boundary/SupplierView.java`: טבלה וטופס עריכת פרטי קשר.
- `client/EventPlannerClient.java`: תקשורת הלקוח דרך OCSF.
- `server/EventPlannerServer.java`: קבלת בקשות וניתובן לבקר.
- `control/SupplierController.java`: בדיקת קלט ושליחת תוצאות.
- `entity/SupplierDAO.java`: שאילתות קריאה ועדכון ב־MySQL.
- `entity/Database.java`: הגדרות וחיבור למסד הנתונים.
- `protocol`: מעטפות הבקשות והתשובות.

`ClientMain` מפעיל את הלקוח; `ServerMain` מפעיל את השרת. קובץ `database/schema.sql` יוצר את הטבלה ואת שש רשומות ההדגמה. שלוש מחלקות התשתית המקוריות של OCSF נשמרות בתיקייה `ocsf`.

## בנייה ובדיקות

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\build.ps1
powershell -ExecutionPolicy Bypass -File .\scripts\test.ps1
```

בדיקת GUI בנוסף לבדיקות הרשת והמסד:

```powershell
mvn test -Deventplanner.integration=true -Deventplanner.gui=true
```

בדיקות האינטגרציה משתמשות ב־MySQL אמיתי, בודקות שמירה וקריאה לאחר הפעלה מחדש של השרת ומשחזרות את פרטי הספק בסיום. יש להריצן על מסד ההדגמה בלבד.

## שרת MySQL קיים

הריצו בו את `database/schema.sql`, צרו משתמש עם הרשאות `SELECT, UPDATE` לטבלת `eventplanner.suppliers`, והעתיקו את `config/database.properties.example` לשם `config/database.properties` עם ההגדרות שלכם. לאחר מכן הפעילו בנפרד את `scripts/start-server.ps1` ואת `scripts/start-client.ps1` במקום את סקריפט ההדגמה.

מומש רק חלק ד׳. חיפוש, הרשמה, הזמנות, תשלומים ושאר תרחישי המערכת אינם כלולים באב־הטיפוס. המערכת מיועדת להדגמה מקומית.
