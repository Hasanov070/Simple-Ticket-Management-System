# Introduction to Spring Framework & Spring Boot

**Tarix:** 30.11.2026  
**Məqsəd:** Spring-in əsas mexanizmlərini anlamaq və gələcəkdə Ticket Management System layihəmdə tətbiq etmək.  
**İş forması:** Nəzəri öyrənmə, kod nümunələrinin təhlili və test sualları. Bu mərhələdə yeni tətbiq yazılması tələb olunmurdu.

## 1. Öyrəndiklərim

### Spring Framework və Spring Boot

Spring Framework Java backend tətbiqlərinin hazırlanmasını asanlaşdırır. Obyektlərin idarə edilməsi, web sorğuları, database ilə işləmək və testlər üçün hazır mexanizmlər təqdim edir. Spring Boot isə Spring Framework üzərində qurulub və onun konfiqurasiyasını asanlaşdırır. Biznes məntiqini yenə proqramçı yazır.

Əsas modul qrupları: Core Container, Web, Data Access/Transactions və Test. Spring Security və Spring Data isə ekosistemdə ayrıca layihələrdir.

### IoC və Dependency Injection

- **IoC (Inversion of Control):** obyektlərin yaradılması və əlaqələndirilməsi kimi işlərin idarəetməsini Spring-ə həvalə etmək prinsipidir.
- **IoC Container:** bu idarəetməni həyata keçirən mexanizmdir.
- **Dependency:** bir obyektin digər obyektə ehtiyac duymasıdır. Məsələn, `TicketMenu` öz işini görmək üçün `TicketService`-dən istifadə edir.
- **Dependency Injection (DI):** dependency-yə istinadın obyektə kənardan ötürülməsidir. DI Spring olmadan da mümkündür.
- **Tight Coupling:** komponentlər bir-birinə sıx bağlıdır, dəyişiklik etmək çətinləşir.
- **Loose Coupling:** uyğun interface və DI vasitəsilə komponentləri daha rahat əvəz etmək mümkündür.

DI test yazmağı da asanlaşdırır: məsələn, real ödəniş xidməti əvəzinə `FakePaymentService` ötürərək real pul çıxılmadan bilet satışını test etmək olar.

| DI növü | İşləmə prinsipi |
| --- | --- |
| Constructor Injection | Dependency obyekt yaranarkən constructor vasitəsilə ötürülür. |
| Setter Injection | Dependency obyekt yarandıqdan sonra setter metodu ilə ötürülür. |
| Field Injection | Spring dependency-ni birbaşa field-ə yerləşdirir (`@Autowired`). |

Constructor Injection məcburi dependency-lər üçün daha uyğun hesab olunur: asılılıqlar aydın görünür, `final` istifadə etmək və Spring-i işə salmadan unit test yazmaq rahatlaşır.

Əvvəlki Ticket Management System layihəmdə istifadə etdiyim yanaşmanın sadələşdirilmiş nümunəsi:

```java
public class TicketMenu {
    private final TicketService ticketService;

    public TicketMenu(TicketService ticketService) {
        this.ticketService = ticketService;
    }
}
```

### Spring Bean və ApplicationContext

- **Bean:** Spring Container-in idarə etdiyi Java obyektidir. `new` ilə yaradılan obyekt avtomatik Bean olmur.
- **ApplicationContext:** Spring IoC Container-in imkanlarını təqdim edən interface-dir. Bean-lərin yaradılması, əlaqələndirilməsi və əldə edilməsinə imkan verir.
- **Singleton:** standart scope-dur; eyni Container daxilində hər Bean tərifi üçün bir obyekt istifadə olunur.
- **Prototype:** Bean hər dəfə Container-dən tələb edildikdə yeni obyekt yaradılır.

```java
TicketService s1 = context.getBean(TicketService.class);
TicketService s2 = context.getBean(TicketService.class);
System.out.println(s1 == s2);
```

Singleton olduqda `true`, adi Prototype Bean olduqda `false` qaytarılır.

### Spring Annotations

| Annotation | Məqsədi |
| --- | --- |
| `@Component` | Ümumi Spring komponentini müəyyən edir. |
| `@Service` | Biznes məntiqinə cavabdeh komponenti göstərir. |
| `@Repository` | Məlumatlarla işləyən komponenti göstərir; uyğun konfiqurasiyada persistence exception translation-a kömək edir. |
| `@Controller` | HTTP sorğularını idarə edir, çox vaxt HTML view qaytarır. |
| `@RestController` | HTTP cavabının body hissəsinə məlumat qaytarır, çox vaxt JSON; `@Controller` + `@ResponseBody`. |
| `@Configuration` | Konfiqurasiya class-ını müəyyən edir. |
| `@Bean` | Metodun qaytardığı obyekti Spring Bean kimi qeydiyyata almağa imkan verir. |
| `@Autowired` | Dependency-nin avtomatik ötürülməsini bildirir. Tək constructor olduqda ayrıca yazılması məcburi deyil. |

`@Component` class, `@Bean` isə metod üzərində istifadə olunur. `@Bean` xarici kitabxanaların obyektlərini qeydiyyata almaq üçün də faydalıdır.

### Spring Boot-un işləmə prinsipi

- **Starter:** müəyyən məqsəd üçün lazım olan dependency-lərin hazır paketidir.
- **Web Starter:** Spring Boot 3 nümunəsində `spring-boot-starter-web` Spring MVC, JSON dəstəyi və standart Embedded Tomcat kimi vasitələri təmin edir.
- **Auto-Configuration:** mövcud kitabxanalar, Bean tərifləri və parametrlərə uyğun konfiqurasiyaları avtomatik hazırlayır.
- **Embedded Tomcat:** Spring Boot tətbiqinin daxilində işləyən web serverdir. Standart port 8080-dir.
- **Localhost:** öz cihazımıza şəbəkə üzərindən müraciət etmək üçün istifadə olunan addır.
- **application.properties / application.yml:** tətbiqin parametrlərini fərqli yazılış formatlarında müəyyən edən fayllardır.

`@SpringBootApplication` üç əsas annotation-ı birləşdirir:

- `@SpringBootConfiguration` — əsas konfiqurasiya (`@Configuration` əsasında).
- `@EnableAutoConfiguration` — avtomatik konfiqurasiyanı aktivləşdirir.
- `@ComponentScan` — uyğun komponentləri axtarır və Bean təriflərini qeydiyyata alır.

### Tətbiq başladıqda

`SpringApplication.run(Main.class, args)` çağırıldıqda sadələşdirilmiş şəkildə:

1. Tətbiqin parametrləri oxunur.
2. ApplicationContext yaradılır.
3. Komponentlər tapılır və uyğun avtomatik konfiqurasiyalar müəyyən edilir.
4. Standart, lazy olmayan Singleton Bean-lər yaradılır və DI həyata keçirilir.
5. Web tətbiqində Embedded Tomcat hazırlanır və işə düşür.
6. Tətbiq istifadəyə hazır olur.

Qeyd: bəzi başlanğıc prosesləri bir-biri ilə əlaqəli şəkildə həyata keçirilir; bu, sərt texniki ardıcıllıq deyil. Prototype və lazy Bean-lər adətən tələb edildikdə yaradılır.

Ticket Management System üçün nümunə sorğu axını:

```text
Client -> Tomcat -> DispatcherServlet -> TicketController
       -> TicketService -> TicketRepository -> Database
```

## 2. Dərs ərzində verdiyim cavabların qiymətləndirilməsi

Aşağıdakı nəticələr söhbətdə yazdığım faktiki cavablara əsaslanır; bunlar yekun 30 suallıq imtahanın nəticələri deyil.

### Düzgün cavablandırdığım anlayışlar

| Mövzu | Cavabımın əsas fikri |
| --- | --- |
| Spring olmadan backend | Mümkündür, sadəcə daha çox işi özümüz görürük. |
| Spring və Java | Spring Java-nı əvəz etmir, onunla işləməyi asanlaşdırır. |
| Spring Boot | Spring Framework ilə işləməyi asanlaşdırır və hazırlıq işlərini avtomatlaşdırır. |
| Spring Boot və Framework | Spring Boot Framework üzərində qurulduğu üçün Framework-ə yenə ehtiyac var. |
| Business Logic | Spring Boot texniki mühiti hazırlayır, metodu proqramçı yazır. |
| IoC və Container | IoC yanaşmadır, obyekti yaradan IoC Container-dir. |
| Dependency | Asılılıqdır; TicketService email göndərmək üçün EmailService-ə ehtiyac duyur. |
| DI variantı | Constructor vasitəsilə dependency qəbul edən B variantını düzgün seçdim. |
| DI və Spring | DI istifadə etmək üçün Spring məcburi deyil. |
| Loose Coupling | Dependency-ni kənardan qəbul etmək onu dəyişdirməyi asanlaşdırır. |
| Constructor Injection | TicketMenu dependency-ni kənardan qəbul edir. |
| Adi Java obyekti | `new Ticket()` avtomatik Bean olmur. |
| Singleton | Standart halda üç dəyişən eyni Bean obyektinə istinad edir. |

### Səhv, natamam və ya düzəliş tələb edən cavablarım

| Mövzu | Cavabımdakı çatışmazlıq | Düzgün izah |
| --- | --- | --- |
| Spring-in idarəetməsi | Spring class-ları idarə edir dedim. | Spring qeydiyyata alınmış class-lardan yaradılan obyektləri idarə edir. |
| IoC | Əvvəl IoC-ni menecerin özü kimi izah etdim. | IoC prinsipdir; menecer IoC Container-dir. Sonradan fərqi düzgün izah etdim. |
| DI | EmailService-in TicketService daxilində yaradıldığını dedim. | DI zamanı dependency kənarda hazırlanır və ona istinad constructor, setter və ya field vasitəsilə ötürülür. |
| DI-nin faydası | Əsas faydanı işin sürətlənməsi ilə əlaqələndirdim. | Əsas faydalar çeviklik, daha zəif bağlılıq və test rahatlığıdır; proqramın icra sürətinin artması zəmanətli deyil. |
| Tight Coupling | Obyekti dəyişdirmək olmur dedim. | Dəyişmək mümkündür, sadəcə daha çox kod dəyişikliyi tələb oluna bilər. |
| DI və JUnit | Konkret həlli bilmədim; ödəniş nümunəsinə yalnız həll edilə biləcəyini dedim. | Real dependency əvəzinə uyğun fake/mock obyekt ötürərək yan təsirlər olmadan test etmək mümkündür. |
| Constructor Injection | Dependency ilə field anlayışlarını qarışdırdım. | Constructor dependency obyektinə istinadı qəbul edir; field həmin istinadı saxlayır. |
| `new TicketMenu()` | Constructor-un tələb etdiyi arqumenti tam dəqiq izah etmədim. | Nümunədə parametrsiz constructor yoxdur; TicketService tipində arqument verilməlidir. |
| Spring Bean | Sadəcə normal Java obyekti dedim. | Əsas şərt obyektin Spring Container tərəfindən idarə edilməsidir. |
| Bean və IoC Container | IoC prinsipini qeyd etdim, Container ilə Bean fərqini tam izah etmədim. | Container idarə edən mexanizm, Bean idarə olunan obyektdir. |
| Bütün obyektlərin Bean olmaması | Səbəbi dependency yaradılması ilə əlaqələndirdim. | Bütün obyektlərin Spring idarəetməsinə ehtiyacı yoxdur. Bean-in dependency-si olması məcburi deyil. |

## 3. Yekun imtahan nəticəm

İmtahan 30 multiple-choice sualdan ibarətdir. Hər düzgün cavab 1 baldır.

| Göstərici | Nəticə |
| --- | --- |
| Ümumi sual sayı | 30 |
| Düzgün cavab sayı | 28 |
| Səhv cavab sayı | 2 |
| Ümumi bal | 28 / 30 |
| Faiz | 93,33% (imtahan ekranında 93%) |
| Qiymətləndirmə | Əla |

**Nəticə:** 30 sualdan 28-ni düzgün, 2-ni səhv cavablandırdım. 28/30 bal topladım.

**Mənbə:** 30.11.2026 tarixində paylaşdığım imtahan nəticəsinin ekran görüntüsü və sonradan təqdim etdiyim bütün 30 sualın cavablarına dair yekun hesabat. Hesabatda 10-cu və 29-cu sualların səhv cavablandırıldığı göstərilir; qalan 28 sualda seçimim düzgün cavabla eynidir.

### Mövzular üzrə nəticələrim

| Mövzu | Düzgün | Səhv | Nəticə |
| --- | ---: | ---: | ---: |
| Spring Framework | 3 | 0 | 3/3 |
| IoC | 3 | 0 | 3/3 |
| Dependency Injection | 4 | 1 | 4/5 |
| Bean və ApplicationContext | 5 | 0 | 5/5 |
| Spring Annotations | 5 | 0 | 5/5 |
| Spring Boot | 6 | 0 | 6/6 |
| Praktiki ssenarilər | 2 | 1 | 2/3 |
| **Cəmi** | **28** | **2** | **28/30** |

### İmtahanda səhv etdiyim suallar

**10-cu sual — Məcburi dependency-lər üçün hansı Injection növü tövsiyə olunur?**

- Mənim cavabım: A) Field Injection.
- Düzgün cavab: C) Constructor Injection.
- Öyrəndiyim: Constructor Injection dependency-ləri aydın göstərir, məcburi dependency-nin obyekt yaradılarkən verilməsini tələb edir, `final` field istifadəsinə imkan verir və unit testləri asanlaşdırır.

**29-cu sual — Controller Service-dən, Service isə Repository-dən asılıdır. Bean-lərin yaradılma ardıcıllığı necə olmalıdır?**

- Mənim cavabım: A) Controller → Service → Repository.
- Düzgün cavab: B) Repository → Service → Controller.
- Öyrəndiyim: Constructor Injection zamanı dependency əvvəlcə hazır olmalıdır. Repository Service-ə, Service isə Controller-ə ötürülür. Mən HTTP sorğusunun hərəkət ardıcıllığı ilə Bean-lərin yaradılma ardıcıllığını qarışdırmamalıyam.

```text
Bean-lərin yaradılması: Repository → Service → Controller
HTTP sorğusunun axını: Controller → Service → Repository
```

## 4. Nəticə və təkrar etməli olduğum mövzular

Spring Framework və Spring Boot arasındakı fərqi, IoC və DI-nin əsas məntiqini, Bean, ApplicationContext, annotation-lar və tətbiqin başlanğıc prosesini nəzəri olaraq öyrəndim. Yekun imtahanın nəticəsinə əsasən xüsusilə məcburi dependency-lər üçün Constructor Injection seçiminin səbəblərini və Bean-lərin yaradılma ardıcıllığını təkrarlamalıyam (10-cu və 29-cu suallar). Növbəti məqsəd bu anlayışları Ticket Management System layihəmdə praktik şəkildə tətbiq etməkdir.

## 5. Yekun imtahanın sualları və cavabları

Aşağıda keçirilmiş 30 suallıq testin bütün sualları, variantları və düzgün cavab açarı qeyd olunub. İmtahan nəticəm 28/30-dur (28 düzgün, 2 səhv). Hər sual üzrə seçdiyim variant və düzgün cavab təqdim etdiyim yekun imtahan hesabatına əsasən qeyd olunub. 10-cu və 29-cu suallar səhv, digər 28 sual düzgün cavablandırılıb.

### Cavab cədvəli

| Sual | Seçdiyim cavab | Düzgün cavab | Nəticə |
| --- | --- | --- | --- |
| 1 | B | B | ✅ Düzgün |
| 2 | C | C | ✅ Düzgün |
| 3 | A | A | ✅ Düzgün |
| 4 | D | D | ✅ Düzgün |
| 5 | B | B | ✅ Düzgün |
| 6 | C | C | ✅ Düzgün |
| 7 | A | A | ✅ Düzgün |
| 8 | D | D | ✅ Düzgün |
| 9 | B | B | ✅ Düzgün |
| 10 | A | C | ❌ Səhv |
| 11 | A | A | ✅ Düzgün |
| 12 | D | D | ✅ Düzgün |
| 13 | B | B | ✅ Düzgün |
| 14 | C | C | ✅ Düzgün |
| 15 | A | A | ✅ Düzgün |
| 16 | D | D | ✅ Düzgün |
| 17 | B | B | ✅ Düzgün |
| 18 | C | C | ✅ Düzgün |
| 19 | A | A | ✅ Düzgün |
| 20 | D | D | ✅ Düzgün |
| 21 | B | B | ✅ Düzgün |
| 22 | C | C | ✅ Düzgün |
| 23 | A | A | ✅ Düzgün |
| 24 | D | D | ✅ Düzgün |
| 25 | B | B | ✅ Düzgün |
| 26 | C | C | ✅ Düzgün |
| 27 | A | A | ✅ Düzgün |
| 28 | D | D | ✅ Düzgün |
| 29 | A | B | ❌ Səhv |
| 30 | C | C | ✅ Düzgün |

### Suallar və variantlar

#### Spring Framework

**1. Spring Framework və Spring Boot arasında əsas fərq nədir?**

- A) Spring Boot Java-nı əvəz edir
- B) Spring Framework əsas mexanizmləri təqdim edir, Spring Boot onların istifadəsini və konfiqurasiyasını asanlaşdırır
- C) Spring Framework yalnız database ilə işləyir
- D) Spring Boot Spring Framework-dən asılı deyil

**Düzgün cavab:** B) Spring Framework əsas mexanizmləri təqdim edir, Spring Boot onların istifadəsini və konfiqurasiyasını asanlaşdırır  
**Seçdiyim cavab:** B) Spring Framework əsas mexanizmləri təqdim edir, Spring Boot onların istifadəsini və konfiqurasiyasını asanlaşdırır  
**Nəticə:** ✅ Düzgün.

**2. Spring Framework istifadə etmədən Java backend hazırlamaq mümkündürmü?**

- A) Xeyr
- B) Yalnız database olmasa
- C) Bəli, amma daha çox texniki işi özümüz görməli ola bilərik
- D) Yalnız Spring Boot istifadə etsək

**Düzgün cavab:** C) Bəli, amma daha çox texniki işi özümüz görməli ola bilərik  
**Seçdiyim cavab:** C) Bəli, amma daha çox texniki işi özümüz görməli ola bilərik  
**Nəticə:** ✅ Düzgün.

**3. Spring Core Container-in əsas vəzifəsi nədir?**

- A) Obyektləri yaratmaq, idarə etmək və əlaqələndirmək
- B) HTML dizayn etmək
- C) SQL sorğularını yazmaq
- D) Java-nı kompüterə quraşdırmaq

**Düzgün cavab:** A) Obyektləri yaratmaq, idarə etmək və əlaqələndirmək  
**Seçdiyim cavab:** A) Obyektləri yaratmaq, idarə etmək və əlaqələndirmək  
**Nəticə:** ✅ Düzgün.

#### IoC

**4. IoC nədir?**

- A) Java obyekti
- B) Spring annotation-ı
- C) Database idarəetmə sistemi
- D) İdarəetməni başqa mexanizmə həvalə etmək prinsipi

**Düzgün cavab:** D) İdarəetməni başqa mexanizmə həvalə etmək prinsipi  
**Seçdiyim cavab:** D) İdarəetməni başqa mexanizmə həvalə etmək prinsipi  
**Nəticə:** ✅ Düzgün.

**5. Spring-də Bean obyektlərini hansı mexanizm idarə edir?**

- A) Tomcat
- B) IoC Container
- C) Maven
- D) JUnit

**Düzgün cavab:** B) IoC Container  
**Seçdiyim cavab:** B) IoC Container  
**Nəticə:** ✅ Düzgün.

**6. IoC və Dependency Injection arasında hansı əlaqə var?**

- A) Tamamilə eyni anlayışlardır
- B) DI database ilə işləmək üçündür
- C) IoC prinsipdir, DI isə onu həyata keçirməyin üsullarından biridir
- D) IoC DI-nın annotation-ıdır

**Düzgün cavab:** C) IoC prinsipdir, DI isə onu həyata keçirməyin üsullarından biridir  
**Seçdiyim cavab:** C) IoC prinsipdir, DI isə onu həyata keçirməyin üsullarından biridir  
**Nəticə:** ✅ Düzgün.

#### Dependency Injection

**7. Aşağıdakı kodda TicketService-in dependency-si hansıdır?**

```java
public class TicketService {
    private final EmailService emailService;

    public TicketService(EmailService emailService) {
        this.emailService = emailService;
    }
}
```

- A) EmailService
- B) TicketService
- C) Constructor
- D) this

**Düzgün cavab:** A) EmailService  
**Seçdiyim cavab:** A) EmailService  
**Nəticə:** ✅ Düzgün.

**8. Yuxarıdakı kodda hansı Injection növü istifadə olunub?**

- A) Field Injection
- B) Setter Injection
- C) Injection istifadə olunmayıb
- D) Constructor Injection

**Düzgün cavab:** D) Constructor Injection  
**Seçdiyim cavab:** D) Constructor Injection  
**Nəticə:** ✅ Düzgün.

**9. Aşağıdakı kodun əsas problemi nədir?**

```java
public class TicketService {
    private EmailService email = new EmailService();
}
```

- A) Java-da new istifadə etmək olmaz
- B) TicketService konkret EmailService-in yaradılmasına sıx bağlanır
- C) EmailService avtomatik Singleton olur
- D) Constructor Injection istifadə olunub

**Düzgün cavab:** B) TicketService konkret EmailService-in yaradılmasına sıx bağlanır  
**Seçdiyim cavab:** B) TicketService konkret EmailService-in yaradılmasına sıx bağlanır  
**Nəticə:** ✅ Düzgün.

**10. Hansı Injection növü məcburi dependency-lər üçün daha çox tövsiyə olunur?**

- A) Field Injection
- B) Setter Injection
- C) Constructor Injection
- D) Heç biri

**Düzgün cavab:** C) Constructor Injection  
**Seçdiyim cavab:** A) Field Injection  
**Nəticə:** ❌ Səhv.

**11. JUnit testində real pul çıxılmasının qarşısını DI vasitəsilə necə ala bilərik?**

- A) FakePaymentService obyektini kənardan ötürərək
- B) Database-i silərək
- C) Bütün metodları static edərək
- D) Tomcat-in portunu dəyişərək

**Düzgün cavab:** A) FakePaymentService obyektini kənardan ötürərək  
**Seçdiyim cavab:** A) FakePaymentService obyektini kənardan ötürərək  
**Nəticə:** ✅ Düzgün.

#### Bean və ApplicationContext

**12. Spring Bean nədir?**

- A) Spring-in xüsusi proqramlaşdırma dili
- B) Bütün Java class-ları
- C) Database-də saxlanılan məlumat
- D) Spring Container tərəfindən idarə olunan Java obyekti

**Düzgün cavab:** D) Spring Container tərəfindən idarə olunan Java obyekti  
**Seçdiyim cavab:** D) Spring Container tərəfindən idarə olunan Java obyekti  
**Nəticə:** ✅ Düzgün.

**13. Aşağıdakı kodda obyekt avtomatik Spring Bean olurmu?**

```java
Ticket ticket = new Ticket();
```

- A) Bəli, bütün Java obyektləri Bean-dir
- B) Xeyr, Spring tərəfindən avtomatik idarə olunmur
- C) Bəli, əgər Maven istifadə olunursa
- D) Bəli, Singleton olur

**Düzgün cavab:** B) Xeyr, Spring tərəfindən avtomatik idarə olunmur  
**Seçdiyim cavab:** B) Xeyr, Spring tərəfindən avtomatik idarə olunmur  
**Nəticə:** ✅ Düzgün.

**14. ApplicationContext-in əsas rolu nədir?**

- A) HTTP sorğularını internetə göndərmək
- B) Java kodunu compile etmək
- C) IoC Container-in imkanlarını təqdim etmək və Bean-lərlə işləmək
- D) Database yaratmaq

**Düzgün cavab:** C) IoC Container-in imkanlarını təqdim etmək və Bean-lərlə işləmək  
**Seçdiyim cavab:** C) IoC Container-in imkanlarını təqdim etmək və Bean-lərlə işləmək  
**Nəticə:** ✅ Düzgün.

**15. Standart Singleton Scope istifadə olunursa, nəticə nə olacaq?**

```java
TicketService s1 = context.getBean(TicketService.class);
TicketService s2 = context.getBean(TicketService.class);

System.out.println(s1 == s2);
```

- A) true
- B) false
- C) null
- D) Compilation error

**Düzgün cavab:** A) true  
**Seçdiyim cavab:** A) true  
**Nəticə:** ✅ Düzgün.

**16. Aşağıdakı kodda getBean() üç dəfə çağırılsa, neçə obyekt yaranar?**

```java
@Service
@Scope("prototype")
public class TicketService {
}
```

- A) 0
- B) 1
- C) 2
- D) 3

**Düzgün cavab:** D) 3  
**Seçdiyim cavab:** D) 3  
**Nəticə:** ✅ Düzgün.

#### Spring Annotations

**17. Biznes məntiqini yerinə yetirən TicketService üçün hansı annotation daha uyğundur?**

- A) @Repository
- B) @Service
- C) @Controller
- D) @Bean

**Düzgün cavab:** B) @Service  
**Seçdiyim cavab:** B) @Service  
**Nəticə:** ✅ Düzgün.

**18. Biletləri PostgreSQL database-də saxlayan class üçün hansı annotation daha uyğundur?**

- A) @Autowired
- B) @RestController
- C) @Repository
- D) @Configuration

**Düzgün cavab:** C) @Repository  
**Seçdiyim cavab:** C) @Repository  
**Nəticə:** ✅ Düzgün.

**19. @RestController hansı annotation-ların birləşməsidir?**

- A) @Controller + @ResponseBody
- B) @Service + @Repository
- C) @Bean + @Autowired
- D) @Configuration + @ComponentScan

**Düzgün cavab:** A) @Controller + @ResponseBody  
**Seçdiyim cavab:** A) @Controller + @ResponseBody  
**Nəticə:** ✅ Düzgün.

**20. @Component ilə @Bean arasında əsas fərq nədir?**

- A) @Bean Spring tərəfindən idarə edilmir
- B) @Component yalnız database üçündür
- C) Heç bir fərq yoxdur
- D) @Component class üzərində, @Bean isə metod üzərində istifadə edilir

**Düzgün cavab:** D) @Component class üzərində, @Bean isə metod üzərində istifadə edilir  
**Seçdiyim cavab:** D) @Component class üzərində, @Bean isə metod üzərində istifadə edilir  
**Nəticə:** ✅ Düzgün.

**21. Aşağıdakı kodda @Autowired yazmağa ehtiyac varmı?**

```java
@Service
public class TicketService {
    private final EmailService email;

    public TicketService(EmailService email) {
        this.email = email;
    }
}
```

- A) Bəli, həmişə məcburidir
- B) Xeyr, class-ın yalnız bir constructor-u var
- C) Bəli, çünki field final-dır
- D) Xeyr, çünki burada DI yoxdur

**Düzgün cavab:** B) Xeyr, class-ın yalnız bir constructor-u var  
**Seçdiyim cavab:** B) Xeyr, class-ın yalnız bir constructor-u var  
**Nəticə:** ✅ Düzgün.

#### Spring Boot

**22. Spring Boot Starter nədir?**

- A) Web server
- B) Spring Bean
- C) Müəyyən məqsəd üçün lazım olan dependency-lərin hazır paketi
- D) Java constructor-u

**Düzgün cavab:** C) Müəyyən məqsəd üçün lazım olan dependency-lərin hazır paketi  
**Seçdiyim cavab:** C) Müəyyən məqsəd üçün lazım olan dependency-lərin hazır paketi  
**Nəticə:** ✅ Düzgün.

**23. Auto-Configuration hansı işi görür?**

- A) Mövcud kitabxanalara və parametrlərə əsasən uyğun konfiqurasiyaları hazırlayır
- B) Bütün biznes məntiqini yazır
- C) Bütün class-ları Bean edir
- D) GitHub repository yaradır

**Düzgün cavab:** A) Mövcud kitabxanalara və parametrlərə əsasən uyğun konfiqurasiyaları hazırlayır  
**Seçdiyim cavab:** A) Mövcud kitabxanalara və parametrlərə əsasən uyğun konfiqurasiyaları hazırlayır  
**Nəticə:** ✅ Düzgün.

**24. Embedded Tomcat nədir?**

- A) Database
- B) Spring annotation-ı
- C) JUnit kitabxanası
- D) Spring Boot tətbiqinin daxilində işləyən web server

**Düzgün cavab:** D) Spring Boot tətbiqinin daxilində işləyən web server  
**Seçdiyim cavab:** D) Spring Boot tətbiqinin daxilində işləyən web server  
**Nəticə:** ✅ Düzgün.

**25. @SpringBootApplication arxasında hansı əsas annotation-lar dayanır?**

- A) @Service, @Repository, @Autowired
- B) @SpringBootConfiguration, @EnableAutoConfiguration, @ComponentScan
- C) @Bean, @Scope, @Controller
- D) @Component, @Repository, @RestController

**Düzgün cavab:** B) @SpringBootConfiguration, @EnableAutoConfiguration, @ComponentScan  
**Seçdiyim cavab:** B) @SpringBootConfiguration, @EnableAutoConfiguration, @ComponentScan  
**Nəticə:** ✅ Düzgün.

**26. Aşağıdakı konfiqurasiyanın nəticəsi nədir?**

```properties
server.port=9090
```

- A) 9090 Bean yaradılır
- B) Database-in adı dəyişir
- C) Web server 9090 portunda işləyir
- D) Spring Boot dayanır

**Düzgün cavab:** C) Web server 9090 portunda işləyir  
**Seçdiyim cavab:** C) Web server 9090 portunda işləyir  
**Nəticə:** ✅ Düzgün.

**27. Standart, lazy olmayan Singleton Bean-lər nə zaman yaradılır?**

- A) Tətbiq başladıqda, ApplicationContext hazırlanarkən
- B) Hər HTTP sorğusunda
- C) Tətbiq bağlandıqda
- D) Java kodunu yazarkən

**Düzgün cavab:** A) Tətbiq başladıqda, ApplicationContext hazırlanarkən  
**Seçdiyim cavab:** A) Tətbiq başladıqda, ApplicationContext hazırlanarkən  
**Nəticə:** ✅ Düzgün.

#### Praktiki ssenarilər

**28. Bu class üçün Spring Container-də EmailService Bean-i yoxdursa, nə baş verə bilər?**

```java
@Service
public class TicketService {
    private final EmailService email;

    public TicketService(EmailService email) {
        this.email = email;
    }
}
```

- A) Spring avtomatik email göndərmə kodu yazır
- B) Heç bir problem yaranmır
- C) TicketService Prototype olur
- D) Məcburi dependency tapılmadığı üçün tətbiqin başlaması uğursuz ola bilər

**Düzgün cavab:** D) Məcburi dependency tapılmadığı üçün tətbiqin başlaması uğursuz ola bilər  
**Seçdiyim cavab:** D) Məcburi dependency tapılmadığı üçün tətbiqin başlaması uğursuz ola bilər  
**Nəticə:** ✅ Düzgün.

**29. Controller Service-dən, Service isə Repository-dən asılıdır. Constructor Injection üçün hansı yaradılma ardıcıllığı uyğundur?**

- A) Controller → Service → Repository
- B) Repository → Service → Controller
- C) Service → Controller → Repository
- D) Hamısı mütləq eyni anda yaradılmalıdır

**Düzgün cavab:** B) Repository → Service → Controller  
**Seçdiyim cavab:** A) Controller → Service → Repository  
**Nəticə:** ❌ Səhv.

**30. İstifadəçi GET /tickets sorğusunu göndərdikdə hansı ardıcıllıq daha düzgündür?**

- A) Database → Browser → Controller
- B) Service → Tomcat → Browser
- C) Tomcat → DispatcherServlet → Controller → Service → Repository
- D) Repository → Tomcat → Controller

**Düzgün cavab:** C) Tomcat → DispatcherServlet → Controller → Service → Repository  
**Seçdiyim cavab:** C) Tomcat → DispatcherServlet → Controller → Service → Repository  
**Nəticə:** ✅ Düzgün.

