package az.example.tickets.service;

import az.example.tickets.entity.Ticket;
import az.example.tickets.enums.TicketPriority;
import az.example.tickets.enums.TicketStatus;
import az.example.tickets.exception.DuplicateTicketException;
import az.example.tickets.exception.TicketNotFoundException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TicketService {

    /*Biz Overall lahiyeye baxsaq gorerik ki, bizden istenilen funksiyalar uchun ID onemlidi
    * createTicket() - > yeni ticket yaradir
    * getAllTickets() - > butun ticketleri bize gosterir geri qaytarir
    * changeTicketStatus() - > Ticketin statusunu deyishir
    * deleteTicket() - > Ticketi silir
    * getTicketById() - > ID uzre Ticket axtarir
    * getTicketByStatus() - > Statusa gore filter tetbiq edir
    * getTicketsByPriority() - > Verdiyimiz priority-e gore ticketleri qaytarir
    */


    private final Map<Long, Ticket> tickets = new LinkedHashMap<>();  // private oldugu uchun diger classlar bu field-e birbasha chata bilmir
    // diger classlar terefinden mudaxile olunmasin
    // final oldugu uchun tickets-e sonradan bashqa Map vere bilmirik
    // Amma hemin Map-e put() ile bilet elave ede ve remove() ile bilet sile bilirik
    // Ticket-deki id de final-dir. Long-un oz deyeri de deyishmir, ona gore biletin ID-si sabit qalir

    // Yeni ticket yaradanda evvelce bu ID-nin sistemde olub olmadigini yoxlayiriq
    // ID varsa DuplicateTicketException atiriq. Bu bizim yazdigimiz custom exception-dir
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
        // put() Map-in metodudur. Burda ID-ni key, Ticket obyektini ise value kimi saxlayiriq
     tickets.put(id, ticket);

     // Return ticketin sebebi odurki bu yaratdigimiz funksiya sonda bize bir bilet qaytarmalidi ve biz bileti
        // istifade ede bilmeliyik ona gore sonda return ticket edirik.

        /*Sual yarana bilerki, bes biz LinkedHashMap istifade edirik onsuz bunu saxlaycaqda niye return edirik
        * axi?  "tickets.put(id, ticket); funksiyasi sadece obyekti linkedhashmapda saxlayir. Bize lazimdirki
        * Main.java faylinda istifade ede bilek ona gore return etmeliyik.*/

        /*Elave bir sual da yarana bilerki eger biz return ticket yazmasaydiq ne olardi?
         * createTicket() metodunun return tipi Ticket-dir. return setrini silsek,
         * compiler missing return statement xetasi verecek.
         * void yazsaq ticket-i Map-de saxlaya bilerik, amma chagiran kod
         * yaranan Ticket obyektini geri almayacaq.*/


     return ticket;
    }
// GetAllTickets funksiyasi.
/*
 * ArrayList ve LinkedList List-in novleridir. HashSet ise Set-in novudur.
 * HashSet tekrar element saxlamir ve iteration sirasina zemanet vermir.
 *
 * Sirani bizim LinkedHashMap saxlayir. tickets.values() ticketleri hemin sirayla
 * verir. ArrayList de LinkedList de bu sirani kocure bilerdi.
 * Biz ArrayList sechirik chunki bize siyahini oxumaq ve lazim olanda
 * index ile ticket goturmek rahatdir. ArrayList-de get(i) O(1)-dir.
 *
 * LinkedList-in evveline ve sonuna elave etmek O(1)-dir.
 * Elave edeceyimiz yer artiq melumdursa, linkleri deyishmek de O(1)-dir.
 * Amma ortaya index ile elave edende evvelce hemin yere chatmaq lazimdir.
 * Ona gore emeliyyat en pis halda O(n) vaxt aparir.
 */
    public List<Ticket> getAllTickets(){
        return new ArrayList<>(tickets.values());
    }



    public Ticket getTicketById(Long id){

        Ticket ticket = tickets.get(id);

        if (ticket == null){

            throw new TicketNotFoundException(id);
        }

        return ticket;
    }

    // getTicketByStatus funksiyasi
    public  List<Ticket> getTicketsByStatus(TicketStatus ticketStatus){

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


    // getTicketsByPriority funksiyasi
    // Eyni qayda burda da ishleyir, for-each ile her ticketin priority-sini yoxlayiriq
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

    // Metod ticketin statusunu deyishir ve chagiran koda deyer qaytarmir.
    public void changeTicketStatus(Long id, TicketStatus newticketStatus){

        Ticket ticket = getTicketById(id);
       ticket.changeTicketStatus(newticketStatus);

    }


    // Burda ticketin bashligini, description-unu ve priority-sini yenileyirik.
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


/*Biz TicketService classin da biletleri LinkedHashMap ichersinde saxlayiriq. Burda
* key ticketin IDsi value ise Ticketin obyektidir. Sual yarana bilerki, niye siralamaq uchun
* evvelce yeni ArrayList yaradiriq. Chunki sort() listin metodudur. Ona gore evvel
* tickets.values() ile Map-deki Ticket obyektlerini goturub yeni ArrayList e yigiriq.
*
*
* Indi elimizde siyahi var, amma Javaya demeliyik ki, ticketleri neye gore siralasin.
* Meselen istesek IDye gore siralaya bilerik amma bizim mbu metodda esas meqsedimiz zamana yeni
* yaranma tarixine gore siralamaqdi.
*
*
* Burda onceden sadece oxhsaqliq kimi demek istemishdim, amma iki ticketin muqayise olunmasi
* oz ozune bubble sort kimi demek deil. Bilirik ki bubble sort da qonshu elementler muqayise
* olunur ve lazim olanda yerleri deyihsdirilir. Bizim kodda muqayise qaydasini Comparator a
* veririk siralama emeliyyatlani ise list.sort() yerine yetirir.*/

    public List<Ticket> getTicketsSortedByCreatedAt() {

        List<Ticket> list = new ArrayList<>(tickets.values());

        list.sort(Comparator.comparing(ticket -> ticket.getCreatedAt()));

        return list;
    }



}
