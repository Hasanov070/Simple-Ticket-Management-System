package az.example.tickets.service;

import az.example.tickets.entity.Ticket;
import az.example.tickets.enums.TicketPriority;
import az.example.tickets.enums.TicketStatus;
import az.example.tickets.exception.DuplicateTicketException;
import az.example.tickets.exception.TicketNotFoundException;

import java.util.*;

public class TicketService {

    /*Biz Overall lahiyeye baxsaq gorerik ki, bizden istenilen funksiyalar uchun ID onemlidi
    * createTicket() - > yeni ticket yaradir
    * getAllTickets() - > butun ticketleri bize gosterir geri qaytarir
    * getTicketByID() - > ID uzre Ticket axtarir
    * getTicketsByStatus() - > Status gore filter tetbiq edir
    * getHighPriorityTickets() - > HIGH prioritetli ticketleri tapir ve gosterir
    * changeTicketStatus() - > Ticketin statusunu deyishir
    * deleteTicket() - > Ticketi silir
    *
    *
    * Burdan gormush olariq ki, bize emeliyatlar uchun ne tezlik onemlidi. Bu sebebden anlayiriqki
    * HashMap O(1) vaxt teleb edir ortalama amma Digerleri O(n) daha yavash. Elave olaraq bizde
    * biz geleceye yonumlu bir applikasiya yaziriqsa bizde TicketService mumkun qeder istediyimiz soruglara tez bir shekilde cavab vermeyi vacibdir
    * Bu sebebden HashMap da sira uygunlugu olmadigindan LinkedHashMap istifade elemek daha uygun olarki gelecek de funksiyanliglara meselen istifadechi
    * terefinden yaranmish son iki bilet uzre emeliyyatlari tapmaq ve uzerinde ishlemek uchun daha elverishli olacaqdir. Bu hissede men ozumde try ederek
    * oyreneceyem*/


    private final Map<Long, Ticket> tickets = new LinkedHashMap<>(); // private final adinini vermekde esas sebebimiz odurki, IDler deyishilmesin
    // diger classlar terefinden mudaxile olunmasin

// Biz yeni ticket yaradanda esas meqsedimiz yaranan ticketin idsinin sistemde olub olmadigini yoxlamaqdirki,
    // bu sebebden customer exception vermishik ki, bunu anlaya bilsin.
    public Ticket createTicket(
            Long id,
            String title,
            String description,
            TicketPriority ticketPriority
    )
    {
     if (tickets.containsKey(id)){
         throw new DuplicateTicketException(id);
     }



     Ticket ticket = new Ticket(
             id,
             title,
             description,
             ticketPriority);
// Ashagida qeyd olunan map.put(key, value) hansiki biz id ve ticketin valuesin birlikde qeyd edirikki ticketle
        //bagli olan ishleri rahat gore bilek LinkedHashMap da istifade olunan bir tooldu.
     tickets.put(id, ticket);

     // Return ticketin sebebi odurki bu yaratdigimiz funksiya sonda bize bir bilet qaytarmalidi ve biz bileti
        // istifade ede bilmeliyik ona gore sonda return ticket edirik.

        /*Sual yarana bilerki, bes biz LinkedHashMap istifade edirik onsuz bunu saxlaycaqda niye return edirik
        * axi?  "tickets.put(id, ticket); funksiyasi sadece obyekti linkedhashmapda saxlayir. Bize lazimdirki
        * Main.java faylinda istifade ede bilek ona gore return etmeliyik.*/

        /*Elave bir sual da yarana bilerki eger biz return ticket yazmasaydiq ne olardi?
        * Hemin momement bize error qaytayacaqdi. Chunki metodun evvelinde ticket yazmishiq sonra hechne yazmamishiq
        * Java bizden sonda nese gozleyir gondermekle bagli. Elave de demek olarki gozlmemesi uchun void yaza bilerik.
        * Dogrudu elemek olar. Ama ele oldugu halda void bize obyektin ozun qaytarmir. Buda bizim ishimizi uzadir.*/


     return ticket;
    }
// GetAllTickets funksiyasi.Oyrenildiyi qeder biz goruruk ki, elimizde 3 cur listing funksiyasi var
/*
 * Biz ticketlerimizi LinkedHashMap ichinde saxlayiriq. Bunun sebeblerinden
 * biri odur ki, ticketler hansi sirayla elave olunubsa, hemin sira qalir.
 * ArrayList ve LinkedList List-in novleridir. HashSet ise Set-in novudur.
 *
 * Burada tickets.values() bize ticketleri hemin sirayla verir.
 * Biz de onlari yeni ArrayList-e yigib geri qaytaririq.
 *
 * LinkedList-in evveline ve sonuna element elave etmek O(1)-dir.
 * Amma ortaya index ile elave etmek istesek, evvelce hemin yere
 * chatmaliyiq. Bu da en pis halda O(n) vaxt aparir.
 */
    public List<Ticket> getAllTickets(){
        return new ArrayList<>(tickets.values());
    }
    /*
     * Bu hisse yeni ArrayList yaradir ve movcud Ticket referanslarini
     * ora kochurur. Siyahidaki referanslarla Map-deki referanslar eyni
     * Ticket obyektlerini gosterir. Buna shallow copy deyirik.
     *
     * Siyahida clear() elesek, Map-den bilet silinmir. Amma siyahidaki
     * biletin statusunu deyishsek, bu deyishiklik Map-de de gorunur.
     *
     * Bunu men asan dilde bele izah ederdim. Dushunun ki, bizim evlerimiz
     * var ve bu evlerin adresleri defterde yazilib. Biz o defterin
     * kopyasini hazirlayib dostumuza veririk. Dostum oz defterinden bir
     * adresi silse ve yaxud yeni adres elave etse, menim defterimde
     * hech ne deyishmez.
     *
     * Amma dostum gedib birinci evi boyasa, men de o eve gedende yeni
     * rengi gorecem. Evin adresi eyni qalir, deyishen evin rengidir.
     * Shallow copy-de de bele olur. Referanslar eyni bileti gosterir
     * ve biletin statusunu deyishende her iki teref bunu gorur.
     *
     * Deep copy-de ise dushunun ki, menim hem Bakida, hem de Sumqayitda
     * eyni gorunushlu iki ayri evim var. Dostum Sumqayitdaki evi sokub
     * yerine magaza tikse, Bakidaki ev oldugu kimi qalacaq. Kodda da
     * her bilet uchun ayri Ticket obyekti yaratsaq, kopyadaki biletin
     * statusunu deyishmek orijinal bilete tesir etmeyecek.
     */

    /*Bunu öz sözlərinlə izah etməyə hazır ol: niyə belə olur, bu nə vaxt problemdir,
    nə vaxt yox? Əlavə olaraq List.copyOf(...) və Collections.unmodifiableList(...) metodlarını araşdır.
     Onlar bu problemi həll edirmi?*/

    /*List.copyOf() ve Collections.unmodifiableList() ikiside dostumun elindeki siyahi
    * vasitesi ile unvan silmesini ve elave etmesini bloklayir. Dostum amma  yene gedib evi boyaya biler
    * List.copyOf() dostuma defterin hemin an chekilmish sheklini verirem, sonra oz defterini yeni unvan
    * yazsan, o unvan shekilde gorunmeyecek
    * Collections.unmodifiableList() - dostum menim defterime baxa bilir. Men deftere yeni unvan yazsam
    * dostumda gorecek. Amma dostum unvana nese yaza bilmir.*/

    /*Bunun bizim code da dushunsek bele deye bilerik ki,
    * Collections.unmodifiableList(tickets) qaytarsaq, chagiran teref list e add, remove, ve ya
    * clear ede bilmir. Amma servis sonradan ticket elave etse, hemin ticket evvel qaytarilan listde gorunur
    *
    *
    * List.copyOf(tickets) chagirsaq, chagiran teref yene listi deyishe bilmir.
    * Servis sonradan Map e ticket elave etse ve ya silse, evvel qaytarilan listdeki elementler oldugu
    * kimi qalir.
    *
    *
    * Her ikisi list e kenardan element elave etmeyin ve silmeyin qarshini alir
    * amma ichindeki obyektleri eynidir. Ticketde setStatus() varsa, onu chagirib
    * servisdeki hemin ticketin statusunu deyishdirmek olar.*/

    /*Esas problem odurki, bir siyahini sadece oxumaq uchun vermishikse,
    * chagiran teref Ticketin statsunu da deyishe ibler. Her iki terefin
    * eyni ticketi deyishmesine qesden icaze vermishikse bu problem deil*/


    public Ticket getTicketById(Long id){

        Ticket ticket = tickets.get(id);

        if (ticket == null){

            throw new TicketNotFoundException(id);
        }

        return ticket;
    }

    // getTicketByStatus funksiyasi
    public  List<Ticket> getTicketByStatus(TicketStatus ticketStatus){

        /*
         * Evvel biz LinkedHashMap-de saxladigimiz butun ticketleri
         * new ArrayList<>(tickets.values()) ile elave bir siyahiya yigirdiq.
         *
         * Sebebi o idi ki, biz adi for loop istifade edirdik
         * ve allTickets.get(i) ile ticketleri indeks uzre gotururduk.
         *
         * Amma oyrenirik ki, filtering etmek ucun butun ticketleri
         * ayrica ArrayList-e kocurmeye ehtiyac yoxdur.
         *
         * tickets.values() bize LinkedHashMap-deki butun Ticket
         * obyektlerine birbasa baxmaq imkani verir.
         *
         * Enhanced for-loop (for-each) istifade ederek
         * ticketleri indeks olmadan bir-bir yoxlaya bilerik.
         *
         * Belelikle lazimsiz allTickets ArrayList-ini silirik
         * ve elave memory istifadesini azaldiriq.
         */
        if(ticketStatus == null){

            throw new IllegalArgumentException("Status boş ola bilməz!");

        }

        List<Ticket> result = new ArrayList<>();

        for (Ticket ticket : tickets.values()){

            if(ticket.getStatus() == ticketStatus){
                result.add(ticket);
            }
        }
        return result;
    }


    // getHighPriorityTickets
    //Eyni qayda burada shamil edirlir enhanced for loopla duzelde bildik
    public List<Ticket> getTicketsByPriority(TicketPriority ticketPriority) {

        if (ticketPriority == null) {
            throw new IllegalArgumentException("Priority boş ola bilməz!");
        }

        List<Ticket> result = new ArrayList<>();

        for (Ticket ticket : tickets.values()) {

            if (ticket.getPriority() == ticketPriority) {
                result.add(ticket);
            }
        }

        return result;
    }

    /*Burada sual yarana bilerki diger methodlarda biz void istifade elemedik amma burda ishledirik
    * sebeb nedir? Sebeb ondan ibaretdirki void olmayanda biz valueni saxlaya bilirik. Indi burda saxlamaq
    * lazim deil sadece statusun deyishirik. Buna gorede bize void lazimdir. Biz voidsiz de yaza bilerdik uygundurda
    * sadece geriye bize nese qaytarmali idi business logicde bizden ele bir shey teleb olunmadigindan biz bele edirik.*/
    public void changeTicketStatus(Long id, TicketStatus newticketStatus){

        Ticket ticket = getTicketById(id);
       ticket.changeTicketStatus(newticketStatus);

    }
// Evvelki methoddan oyrenidyimiz kimi eyni mentiqle istifade edeceyik, changeStatus eledikde void istifade etmishdik
    // bize geri nese qaytarmagin istemirdik. Burda da biz sadece delete ediirik ticketi geri value qaytarmamaldi.

    public void updateTicket(
            Long id,
            String newTitle,
            String newDescription,
            TicketPriority newTicketPriority
    ){
        Ticket ticket = getTicketById(id);
        ticket.updateTicket(
                newTitle,
                newDescription,
                newTicketPriority
        );
    }





    public void deleteTicket(Long id){

        getTicketById(id);

        tickets.remove(id);
    }


    /*Biz TicketServicesinde ki, classda biletleri map icherisinde saxlamishiq ona gorede, mapin ozunu bir basha
    * list.sort() ile siralaya bilmirik. Ona gore ticket values ile butun ticklerin obyektlerini goturub array liste qoyuruq
    * Indi biz bunu siralamaq istesek bele bizim ticketin fieldleri var biz onu demeliyik axi neye gore siralasin
    * Burda da bizim komeyimize comparator chatir. Onun komeyi ile en tez yaradilan ticketden en sonuncu tickete kimi list edir
    * Burada sorting bir nov bubble sorting kim ishleyir. Iki ticket goturur ve onlari vaxtlarina esasen boyuk ve yaxud kichik
    * sheklinde muqayise edir.
    *
    */

    public List<Ticket> getTicketsSortedByCreatedAt() {

        List<Ticket> list = new ArrayList<>(tickets.values());

        list.sort(Comparator.comparing(ticket -> ticket.getCreatedAt()));

        return list;
    }



}
