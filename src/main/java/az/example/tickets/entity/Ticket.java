package az.example.tickets.entity;

import az.example.tickets.enums.TicketPriority;
import az.example.tickets.enums.TicketStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Ticket {


    private final Long id; // Biletin IDsi
    /*Sual yarana bilerki neye gore (private final) istifade eledik chunki
    Mentiqe esasen bilete ID verildikden sonra deyishmemek lazimdir. Private final bunu edir.*/
    private String title; // Biletin bashligi

    private String description; // Bilet haqqda melumat

    private TicketStatus ticketStatus; // Biletin Statusu

    private TicketPriority ticketPriority; //Biletin vacibliyi

    private final LocalDateTime createdAt; // LocalDateTime java-da tarix ve saati saxlamaq uhcun
    // Istifade olunur. Burdada eyni qayda ile ticketin zamani yaradildiqdan sonra onu deyishmek olmaz
    //private olmasi sayesinde bashqa classlar bu fieldleri bir basha deyishe bilmez
    // Constructor, men burda bele bir yanlishiq eledim ki constructor ichine bir method yazmishdim. Bunu etmek olmaz
    // Biz oyrenmishdikki constructor yeni obyekt yaradilarken onun ilkin melumatlarini teyin edir.

    public Ticket(Long id, String title, String description, TicketStatus ticketStatus, TicketPriority ticketPriority){

        // 1. VALIDATION

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Biletin identifikasiya nömrəsi müsbət olmalıdır!"
            );
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Biletin başlığı boş ola bilməz!"
            );
        }

        if (ticketPriority == null) {
            throw new IllegalArgumentException(
                    "Biletin vacibliyi boş ola bilməz!"
            );
        }

        // MELUMATLARI QEYD EDIRIK

        this.id = id;
        this.title = title.trim();
        this.description = description == null ? "" : description;
        this.ticketPriority = ticketPriority;

        // 3. İlkin statusu müəyyən edirik

        if (ticketStatus != null) {
            this.ticketStatus = ticketStatus;
        } else {
            this.ticketStatus = TicketStatus.OPEN;
        }


        this.createdAt = LocalDateTime.now();

        }



        // Yuxarida behs olunan hemin method, indi tam duzgun yerindedir.
    // Bu methodun esas ishi yaranmish ticketin statusunu deyishdirmekdir.
   public void changeTicketStatus(TicketStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Biletin statusu boş ola bilməz!"
            );
        }

        //OPEN den IN_PROGRESS e
       if(this.ticketStatus == TicketStatus.OPEN && newStatus != TicketStatus.IN_PROGRESS){
           throw new IllegalStateException(
                   "OPEN statusundan yalnız IN_PROGRESS statusuna keçmək olar!"
           );
       }

       if (this.ticketStatus == TicketStatus.IN_PROGRESS && newStatus != TicketStatus.CLOSED){
           throw new IllegalStateException(
                   "IN_PROGRESS statusundan yalnız CLOSED statusuna keçmək olar!"
           );
       }

       if(this.ticketStatus == TicketStatus.CLOSED && newStatus != TicketStatus.OPEN){
           throw new IllegalStateException(
                   "CLOSED statusundan yalnız OPEN statusuna keçmək olar!"
           );
       }
        this.ticketStatus = newStatus;


       /*
 * Ticket Status Lifecycle
 *
 *          START
 *            |
 *            v
 *       +----------+
 *       |   OPEN   | <---------+
 *       +----------+           |
 *            |                 |
 *            v                 |
 *     +-------------+          |
 *     | IN_PROGRESS |          | Reopen
 *     +-------------+          |
 *            |                 |
 *            v                 |
 *       +----------+           |
 *       |  CLOSED  | ----------+
 *       +----------+
 *
 * Allowed transitions:
 * OPEN        -> IN_PROGRESS
 * IN_PROGRESS -> CLOSED
 * CLOSED      -> OPEN (Reopen)

        */
    }


    public void updateTicket(
            String newTitle,
            String newDescription,
            TicketPriority newTicketPriority)
    {

        if (newTitle == null || newTitle.isBlank()){
            throw new IllegalArgumentException("Biletin başlığı boş ola bilməz!");
        }

        {
            if(newTicketPriority == null){
                throw  new IllegalArgumentException("Priority boş ola bilməz!");
            }

            this.title = newTitle;
            this.description = newDescription;
            this.ticketPriority = newTicketPriority;
        }
    }


        //Burada getter metodundan istifade ederek private valuelarimizi oxuya bilceyik
        public Long getId() { return id; } // Ticketin IDsin qaytarir
        public String getTitle() { return title; } // Ticketin adin qaytarir
        public String getDescription() { return description; } // Ticketin haqqda yazilmish melumatlari qaytarir
        public TicketStatus getStatus() { return ticketStatus; } //Ticketin hazirki statusunu qaytarir
        public TicketPriority getPriority() { return ticketPriority; } // Ticketin prioritetini qaytarir
        public LocalDateTime getCreatedAt() { return createdAt; }   // Ticketin hansi saatda ve tarixde yarandigini qaytarir

        /* Sual yarana bilerki biz neye gore return istifade edirik, bunun yerine sout da yaza bilerdik ki bize value ni versin.
        * Amma bele bir mesele varki biz biletin IDsi ile yoxlanishlar edeceyik ona gore return qaytarmalidi ki biz hemin value ile test ede bilek*/



// Burda esas meqsedimiz String librarysinden istifade etdiyimiz valuelari bize oxuna bileceyimiz shekilde geri qaytarmasini istyeirik.
    @Override
                public String toString(){
            return "Ticket{id = " + id
                    + ", title = '" + title + '\''
                    + ", description = " + description
                    + ", status = " + ticketStatus
                    + ", priority = " + ticketPriority
                    + ", createdAt = " + createdAt.format(
                                            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                    + '}';
        }


}


