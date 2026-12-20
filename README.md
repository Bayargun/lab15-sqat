# Лаб 15 — Git workflow, PR review, CI

**Овог нэр:** Б.Баяргүн  
**Оюутны код:** B222270085  
**GitHub:** Bayargun · Ганцаарчилсан хувилбар (хамтрагчгүй — Required approvals = 0, review-г «өөр хүний нүдээр» + AI-аар хийсэн)

`results/versions.txt`:
```
openjdk version "17.0.21.0.3" 2026-10-24
OpenJDK Runtime Environment (build 17.0.21.0.3+1-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.0.3+1-1-26.04.1-Ubuntu, mixed mode, sharing)
[1mApache Maven 3.9.12[m
Maven home: /usr/share/maven
Java version: 17.0.21.0.3, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-42-generic", arch: "amd64", family: "unix"
```

Maven төсөл: энгийн тооны машин + гурван хаалгатай CI (`mvn -B verify`):
1. **Checkstyle** (`validate` үе шат) — кодын хэв маяг, зөрчил байвал шууд улаан
2. **Surefire** (`test` үе шат) — нэгжийн тестүүд, нэг ч тест унавал улаан
3. **JaCoCo** (`verify` үе шат) — шугамын хамралт 80%-иас доош бол улаан

Анхны build (`results/mvn-verify-start.txt`): 0 Checkstyle violations, Tests run: 4, Failures: 0, All coverage checks have been met, BUILD SUCCESS.

## Хэсэг 1 — Хамгаалагдсан main

**Ruleset-ийн тохиргоо** (Settings → Rules → Rulesets, Target: `main`, Enforcement: **Active**):
- Require a pull request before merging — Required approvals: **0** (ганцаараа: GitHub авторыг өөрийн PR-ыг approve хийлгэдэггүй)
- Require status checks to pass — **build** (GitHub Actions `ci` workflow-ийн job)
- Require branches to be up to date before merging
- Block force pushes
- Bypass list: **хоосон**

**Шууд push татгалзсан нотолгоо** (`results/direct-push-rejected.txt`):
```
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
! [remote rejected] main -> main (push declined due to repository rule violations)
```
Татгалзсаны дараа `git reset --hard origin/main`-оор локал commit-оо буцаасан. Энэ README болон `results/`-ийн бүх файл зөвхөн PR-аар main-д орсон.

## Хэсэг 2–3 — PR #1: multiply, divide + review
PR #1: https://github.com/Bayargun/lab15-sqat/pull/1

- Анхны хувилбар (`results/mvn-verify-pr1.txt`): 0 Checkstyle violations, Tests run: 10, Failures: 0, All coverage checks have been met, BUILD SUCCESS
- Review-ийн засварын дараа (`results/mvn-verify-pr1-review.txt`): 0 Checkstyle violations, Tests run: 12, Failures: 0, All coverage checks have been met, BUILD SUCCESS

PR-ын тайлбар Лекц 15-ын загвараар **Юу өөрчилсөн / Яагаад / Хэрхэн тестэлсэн** гэсэн гурван хэсэгтэй. Review-г 1 цаг завсарласны дараа `review-checklist.md`-ийн 6 чиглэлээр өөрөө, мөн AI-аар (`review-ai.md`) хийж, олдвор бүрийг PR-ын тухайн **мөрөн дээр inline** сэтгэгдлээр бичиж хариулсан.

| Олдвор | Checklist-ийн чиглэл | Авторын хариу |
|---|---|---|
| `multiply(Integer.MAX_VALUE, 2)` нь чимээгүй overflow болж `-2` буцаана | 1. Зөв байдал | **Зассан** — `Math.multiplyExact` → `ArithmeticException`; тест `multiplyOverflowThrows` |
| `divide(Integer.MIN_VALUE, -1)` нь int-д багтахгүй, `Integer.MIN_VALUE` буцаана | 1. Зөв байдал (BVA) | **Зассан** — тусгай шалгалт → `ArithmeticException`; тест `divideMinValueByMinusOneThrows` |
| divide-ийн Javadoc сөрөг тоонд 0 руу таслах уу, доош бөөрөнхийлөх үү гэдгийг хэлэхгүй | 3. Уншигдах байдал | **Зассан** — Javadoc: `divide(-7, 2) == -3, -4 биш` |
| Сөрөг хуваагчийн (`7 / -2`) тест алга | 2. Тестүүд | **Зассан** — `assertEquals(-3, calc.divide(7, -2))`, нэр `divideTruncatesTowardZero` |
| `divide` нь `double` буцаах нь дээр (AI) | 5. Дизайн | **Няцаасан** — starter-ийн TODO болон `add`, `subtract` int буцаадаг; буцаах төрлийг өөрчлөх нь API өөрчлөлт, энэ PR-ын хүрээнээс гадуур |
| Алдааны мессежийг англиар/i18n-ээр бичих (AI) | 4. Аюулгүй байдал | **Няцаасан** — мессежийн текстийг starter-ийн TODO яг заасан; дотоод бүтэц задруулахгүй тул аюулгүй байдлын асуудал биш |

Засварыг тусдаа commit-оор (`fix: review findings ...`) push хийхэд PR автоматаар шинэчлэгдэж, CI дахин ногоон болсны дараа **Squash and merge** хийсэн.

**AI ба хүний review-ийн харьцуулалт (нэмэлт):** AI 6 олдвор өгснөөс 4-ийг зөвшөөрч, 2-ыг (33%) худал дохио гэж няцаасан нь Лекц 15-ын ~25%-тай ойролцоо. AI хязгаарын утгын overflow-уудыг (`Integer.MAX_VALUE * 2`, `Integer.MIN_VALUE / -1`) хурдан олсон боловч starter-ийн шаардлагыг мэдэхгүй тул буцаах төрөл, мессежийн хэлийг өөрчлөх «сайжруулалт» санал болгосон. Өөрийн review-д 1 цагийн дараа харахад Javadoc-ийн тодорхойгүй байдал хамгийн тод харагдсан. Иймд AI нь эхний шүүлтүүр болж чадах ч олдвор бүрийг шаардлагатай тулгаж шийдэх нь хүний ажил хэвээр байна.

## Хэсэг 4 — PR #2: улаан CI-ийг зориуд үзэх
PR #2: https://github.com/Bayargun/lab15-sqat/pull/2 — 3 commit: Checkstyle улаан → JaCoCo улаан → ногоон.

**1-р commit `feat: percent (deliberately bad)` — 1-р хаалга (Checkstyle) унасан** (`results/pr2-1-checkstyle.txt`, **6** зөрчил):
```
Calculator.java:46:19: Name 'Percent_Of' must match pattern '^[a-z][a-zA-Z0-9]*$'. [MethodName]
Calculator.java:47:9: 'if' construct must use '{}'s. [NeedBraces]
Calculator.java:48:17: '*' is not followed by whitespace. [WhitespaceAround]
Calculator.java:48:17: '*' is not preceded with whitespace. [WhitespaceAround]
Calculator.java:48:23: '/' is not followed by whitespace. [WhitespaceAround]
Calculator.java:48:23: '/' is not preceded with whitespace. [WhitespaceAround]
Calculator.java:[46,19] (naming) MethodName: Name 'Percent_Of' must match pattern '^[a-z][a-zA-Z0-9]*$'.
Calculator.java:[47,9] (blocks) NeedBraces: 'if' construct must use '{}'s.
Calculator.java:[48,17] (whitespace) WhitespaceAround: '*' is not followed by whitespace.
Calculator.java:[48,17] (whitespace) WhitespaceAround: '*' is not preceded with whitespace.
Calculator.java:[48,23] (whitespace) WhitespaceAround: '/' is not followed by whitespace.
Calculator.java:[48,23] (whitespace) WhitespaceAround: '/' is not preceded with whitespace.
```

**2-р commit `style: fix percentOf ...` — хэв маяг зассан, 3-р хаалга (JaCoCo) унасан** (`results/pr2-2-coverage.txt`):
```
[WARNING] Rule violated for bundle lab15-review-ci: lines covered ratio is 0.75, but expected minimum is 0.80
```

**3-р commit `test: percentOf ...` — ногоон** (`results/pr2-3-green.txt`): 0 Checkstyle violations, Tests run: 15, Failures: 0, All coverage checks have been met, BUILD SUCCESS.

**Яагаад эхний логт JaCoCo гараагүй вэ:** Maven-ий lifecycle нь `validate → compile → test → package → verify` гэсэн дараалалтай бөгөөд аль нэг үе шат унавал дараагийнх нь огт ажиллахгүй. Checkstyle-ийн `check` goal нь хамгийн эхний `validate` үе шатанд холбогдсон тул хэв маягийн зөрчил гармагц build зогсож, тестүүд (`test`) болон JaCoCo-гийн хамралтын шалгалт (`verify`) хүртэл хүрээгүй. Хэв маяг зассаны дараа л build `verify` хүртэл явж, тестгүй 3 мөрийн улмаас хамралт 80%-иас доош унасныг JaCoCo барьсан. Тиймээс хаалгуудыг нэг нэгээр нь засах бүрт дараагийн хаалганы алдаа «гарч ирдэг».

## Дүгнэлт
Review нь CI-ийн хэзээ ч барьж чадахгүй зүйлсийг олсон: `Integer.MIN_VALUE / -1` гэх мэт хязгаарын утгын overflow, сөрөг тоонд таслах дүрмийг баримтжуулаагүй Javadoc, тестийн дутуу кейс. Эдгээр нь бүгд Checkstyle, тест, хамралтын хаалгыг ногооноор давж байсан, учир нь хаалга нь зөвхөн бичигдсэн тестээ шалгадаг. Харин CI нь хүний нүдээр хялбар алгасагдах зүйлсийг механикаар, алгасалгүй барьсан: `Percent_Of` нэр, `{}`-гүй `if`, зайгүй операторуудыг нэг ч алдалгүй 6 зөрчил гэж жагсааж, тестгүй 3 мөрийг хамралтын хувиар нь илрүүлсэн. Merge товч улаан CI-тай үед түгжигдсэн нь «санамсаргүй муу код оруулах» боломжийг процессын түвшинд хаадгийг нүдээр харлаа. Лекц 15-ын «жижиг PR, түргэн эргэлт» зарчим батлагдсан: PR #1 нь 60 орчим мөр байсан тул бүх мөрийг checklist-ээр шалгах боломжтой байсан, PR #2-ын commit бүр нэг л хаалганы асуудлыг засаж, Checks-ийн түүхэнд улаан → улаан → ногоон гэж тод харагдсан. Ганцаараа ажиллах үед өөрийн кодыг 1 цагийн дараа «өөр хүний нүдээр» харах ба AI-г эхний шүүлтүүр болгох нь хамтрагчийн оронд хэсэгчлэн ажилласан ч, шийдвэр бүрийг шаардлагатай тулгах нь хүний үүрэг хэвээр байна. Курсын төслүүддээ хамгаалагдсан main, feature branch, CI-ийн гурван хаалга ба checklist-тэй review-г хэрэглэнэ — хамгийн их тохируулга эхэнд нэг л удаа шаардлагатай, дараа нь алдаа main-д орохоос автоматаар сэргийлдэг.

## AI ашиглалт
PR #1-ийн diff-ийг Claude (Anthropic)-д `review-checklist.md`-ийн 6 чиглэлээр review хийлгэсэн (`review-ai.md`), олдвор бүрийг зөвшөөрөх/няцаах шийдвэрийг өөрөө гаргаж PR-ын сэтгэгдэлд баримтжуулсан. Мөн Claude-ийг кодын санал, скрипт болон энэ тайлангийн ноорогт ашигласан; бүх тоо, логийн мөрийг `results/`-аас авсан.

---

### Ажиллуулах
```bash
mvn -B verify
```
Шууд `main`-д push хийхгүй: feature branch → PR → review (`review-checklist.md`) → CI ногоон → merge.
