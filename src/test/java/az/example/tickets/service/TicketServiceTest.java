package az.example.tickets.service;

import az.example.tickets.entity.Ticket;
import az.example.tickets.enums.TicketStatus;
import az.example.tickets.enums.TicketPriority;

import az.example.tickets.exception.DuplicateTicketException;
import az.example.tickets.exception.TicketNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/*Burada ilk defe Junit test yazaraq yazdigimiz metodlari funksiyanliqlari yoxlayaraq oyrenmeye chalishacam. Ilkin etapda biz @Test istifade ediriik
* Bu o demekdirki, @Test JUnite deyir ki, bu method adi method deil, yoxlanilmali olan test methodudur. JUnit de ozu bu methodu tapib ishe salir.Bize main.javani run
* etdirmeye gerek duymur.*/


public class TicketServiceTest {

    private TicketService ticketService;

    @BeforeEach
        //BeforeEach JUnit e deyirki her @Test metodundan evvel hazirliq metodunu chagirsin.
    void setUp() {
        //Her test oz bosh servisi ile bashlamalidir. Meselen createTicket() 1001L Idli biler yaranirsa, deleteTicket()
        // ishe dushende evvelki testin bileti onun servisinde yaranmasin.
        ticketService = new TicketService();
    }

    /*Burada sade bir shekilde biz methodumuzu chaririq meselen burada ilkin etapda men biletin yaranib yaranmadigini yoxlayiram. // Istifadechi ID, title, description ve priority daxil edir.
// TicketService ilkin statusu avtomatik OPEN olaraq teyin edir. burdada eyni qayda da edirik.*/
    @Test
    void createTicketTest() {

        Ticket ticket = ticketService.createTicket(
                1001L,
                "İnternet işləmir",
                "Router da problem var",
                TicketPriority.HIGH
        );

        assertEquals("İnternet işləmir", ticket.getTitle());

        assertEquals("Router da problem var", ticket.getDescription());

        assertEquals(TicketPriority.HIGH, ticket.getPriority());

        assertEquals(TicketStatus.OPEN, ticket.getStatus());

        assertEquals(1001L, ticket.getId());


        /*Bu hissede ise assertEquals methodundan istifade ederek İki dəyərin bərabərliyini yoxlayır. Meselen men burda sadece title larida yoxlaya bilerdim,
         * amma istedim ki diger fieldleri yoxlayib gorek her biri duzgun shekilde yaradacaqdirmi*/

    }

    @Test
    void changeTicketStatusTest() {

        Ticket ticket = ticketService.createTicket(
                1001L,
                "Wi-Fi Problem",
                "Router problem",
                TicketPriority.HIGH
        );
// Openden INPROGRESSe
        ticketService.changeTicketStatus(
                1001L,
                TicketStatus.IN_PROGRESS
        );
// INPROGRESSden Close e ye
        ticketService.changeTicketStatus(
                1001L,
                TicketStatus.CLOSED
        );

        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
    }

    @Test
    void updateTicketTest() {


        Ticket ticket = ticketService.createTicket(
                1001L,
                "Wi-Fi Problem",
                "Router problem",
                TicketPriority.HIGH
        );

        ticketService.updateTicket(
                1001L,
                "Computer Problem",
                "Computer is slow",
                TicketPriority.LOW
        );

        assertEquals("Computer Problem", ticket.getTitle());

        assertEquals("Computer is slow", ticket.getDescription());

        assertEquals(TicketPriority.LOW, ticket.getPriority());

        assertEquals(TicketStatus.OPEN, ticket.getStatus());

        assertEquals(1001L, ticket.getId());
    }


    @Test
    void deleteTicketTest() {


        Ticket ticket = ticketService.createTicket(
                1001L,
                "İnternet işləmir",
                "Router da problem var",
                TicketPriority.HIGH
        );

        ticketService.deleteTicket(1001L);

        assertTrue(ticketService.getAllTickets().isEmpty());

        /*Bu hissede esas anlayishimiz bundan ibaretdir ki, biz assertTrue bize iki valuenin qiymetleri eynidirse bize True value qaytaracaq bununla birlikde biz hemin
         * cavabin real olub olmadigin gore bilirik.*/
    }
    /* Burdada biz esas exceptionlari test edeceyik. Sadece olaraq esas ferq burada assertThrows methpdundan istifade ederek
     * meqsedimiz, yazdigimiz kodun gozlediyimiz exceptioni atib atmadigini gormekdir. Burdada expetionThrows komek edir
     * assertThrows(expectedException, executable); bununla birlikde biz gore bilirik.
     *
     * TicketNotFoundException.class bes bu nedir buda o demekdirki assertThrows gozleyirki TicketNotFoundException bele bir exception gelecek
     * Eger gelse demeli testi pass eliiyr gelmees demeli elemir.
     * */

    @Test
    void TicketNotFoundTest() {

        Ticket ticket = ticketService.createTicket(
                1001L,
                "İnternet işləmir",
                "Router da problem var",
                TicketPriority.HIGH

        );

        assertThrows(
                TicketNotFoundException.class, () -> ticketService.getTicketById(99999L)
        );
    }

    @Test
    void DuplicateTicketTest() {


        ticketService.createTicket(
                1001L,
                "İnternet işləmir",
                "Router da problem var",
                TicketPriority.HIGH
        );

        assertThrows(
                DuplicateTicketException.class, () -> ticketService.createTicket(

                        1001L,
                        "İnternet işləmir",
                        "Router da problem var",
                        TicketPriority.HIGH
                )
        );

    }

    @Test
    void getTicketsByStatusTest() {

        ticketService.createTicket(
                1001L,
                "Internet Problem",
                "Router problem",
                TicketPriority.HIGH
        );

        ticketService.createTicket(
                1002L,
                "Computer Problem",
                "Computer is slow",
                TicketPriority.LOW
        );

        ticketService.createTicket(
                1003L,
                "Printer Problem",
                "Printer is not working",
                TicketPriority.HIGH
        );

        ticketService.changeTicketStatus(
                1002L,
                TicketStatus.IN_PROGRESS
        );
        /*Burada bizim esas meqsedimiz changeByTicket statusunu bir basha method kimi chagirib ne etdiyini test elemekdi.
         * Burdada ona gore biz bir basha methodda cavab ne gelirse bizde (result) gelir onu istifade edirik. Bizim yaratdigimiz
         * ticketlerden ikisi OPENdirse. O zaman result olaraq bize 2 qaytarmlidi*/

        // Act
        List<Ticket> result = ticketService.getTicketsByStatus(
                TicketStatus.OPEN
        );

        // Assert
        assertEquals(2, result.size());
        /*Sual yarana bilerki bes biz niye for loop istifade edirik. Chunki for loop her defesinde her bir ticketi ayri ayri
         * yoxlayaraq OPEN statusunda oldugun yoxlayir.*/
        for (Ticket ticket : result) {
            assertEquals(TicketStatus.OPEN, ticket.getStatus());
        }
    }


    @Test
    void getTicketByPriorityTest() {

        ticketService.createTicket(
                1001L,
                "Internet Problem",
                "Router problem",
                TicketPriority.HIGH
        );

        ticketService.createTicket(
                1002L,
                "Computer Problem",
                "Computer is slow",
                TicketPriority.LOW
        );

        ticketService.createTicket(
                1003L,
                "Printer Problem",
                "Printer is not working",
                TicketPriority.HIGH
        );

        List<Ticket> tickets =
                ticketService.getTicketsByPriority(TicketPriority.HIGH);

        assertEquals(2, tickets.size());

        assertEquals(1001L, tickets.get(0).getId());
        assertEquals(1003L, tickets.get(1).getId());

        assertEquals(TicketPriority.HIGH, tickets.get(0).getPriority());
        assertEquals(TicketPriority.HIGH, tickets.get(1).getPriority());


    }

    @Test
    void createTicketWithInvalidIdTest() {



        /*Burada yoxlamaq isteyirik ki, ID null, 0 ve ya menfi olanda
         * ticket yaranmasin. Her defe sadece ID-ni deyishirik ki,
         * xetanin ID yoxlamasindan geldiyini bilek.*/

        assertThrows(
                IllegalArgumentException.class, () -> ticketService.createTicket(
                        null,
                        "Internet Problem",
                        "Router problem",
                        TicketPriority.HIGH
                )
        );

        assertThrows(
                IllegalArgumentException.class, () -> ticketService.createTicket(
                        0L,
                        "Internet Problem",
                        "Router problem",
                        TicketPriority.HIGH
                )
        );

        assertThrows(
                IllegalArgumentException.class, () -> ticketService.createTicket(
                        -5L,
                        "Internet Problem",
                        "Router problem",
                        TicketPriority.HIGH
                )
        );
    }


    @Test
    void createTicketWithBlankTitleOrNullPriorityTest() {



        /*Birinci yoxlamada bashliq olaraq sadece space veririk.
         * Ikinci yoxlamada bashliq duzgundur, amma priority null-dur.
         * Her iki halda IllegalArgumentException gozleyirik.*/

        assertThrows(
                IllegalArgumentException.class, () -> ticketService.createTicket(
                        1001L,
                        "   ",
                        "Router problem",
                        TicketPriority.HIGH
                )
        );

        assertThrows(
                IllegalArgumentException.class, () -> ticketService.createTicket(
                        1001L,
                        "Internet Problem",
                        "Router problem",
                        null
                )
        );
    }


    @Test
    void changeTicketStatusWithInvalidTransitionTest() {


        Ticket ticket = ticketService.createTicket(
                1001L,
                "Wi-Fi Problem",
                "Router problem",
                TicketPriority.HIGH
        );

        /*Ticket yeni yarananda OPEN olur. Biz birbasha CLOSED etmek
         * isteyirik, amma qaydaya gore evvel IN_PROGRESS olmalidir.*/

        assertThrows(
                IllegalStateException.class, () -> ticketService.changeTicketStatus(
                        1001L,
                        TicketStatus.CLOSED
                )
        );

        assertEquals(TicketStatus.OPEN, ticket.getStatus());

        /*Ticket hele de OPEN-dir. Indi eyni statusu tekrar vermeyi
         * yoxlayiriq. Xeta gelenden sonra status yenede OPEN qalmalidir.*/

        assertThrows(
                IllegalStateException.class, () -> ticketService.changeTicketStatus(
                        1001L,
                        TicketStatus.OPEN
                )
        );

        assertEquals(TicketStatus.OPEN, ticket.getStatus());
    }


    @Test
    void reopenTicketTest() {


        Ticket ticket = ticketService.createTicket(
                1001L,
                "Wi-Fi Problem",
                "Router problem",
                TicketPriority.HIGH
        );

        // Evvel OPEN-den IN_PROGRESS-e kechirik
        ticketService.changeTicketStatus(
                1001L,
                TicketStatus.IN_PROGRESS
        );

        // Sonra ticket-i baglayiriq
        ticketService.changeTicketStatus(
                1001L,
                TicketStatus.CLOSED
        );

        /*Burda yoxlamaq isteyirik ki, bagli ticket-i yeniden
         * achanda statusu OPEN olacaqmi.*/

        ticketService.changeTicketStatus(
                1001L,
                TicketStatus.OPEN
        );

        assertEquals(TicketStatus.OPEN, ticket.getStatus());
    }


    @Test
    void getAllTicketsInsertionOrderTest() {



        /*ID-leri qesden 1003, 1001, 1002 sirasi ile veririk ki,
         * getAllTickets() ticketleri ID-ye gore deyil, elave etdiyimiz
         * siraya gore qaytardigini yoxlaya bilek.*/

        ticketService.createTicket(
                1003L,
                "Internet Problem",
                "Router problem",
                TicketPriority.HIGH
        );

        ticketService.createTicket(
                1001L,
                "Computer Problem",
                "Computer is slow",
                TicketPriority.LOW
        );

        ticketService.createTicket(
                1002L,
                "Printer Problem",
                "Printer is not working",
                TicketPriority.HIGH
        );

        List<Ticket> tickets = ticketService.getAllTickets();

        assertEquals(3, tickets.size());

        assertEquals(1003L, tickets.get(0).getId());
        assertEquals(1001L, tickets.get(1).getId());
        assertEquals(1002L, tickets.get(2).getId());
    }

    @Test
    void sortTicketsByCreatedAt() {
        ticketService.createTicket(300L, "Printer problem", "", TicketPriority.LOW);
        ticketService.createTicket(100L, "Internet problem", "", TicketPriority.HIGH);
        ticketService.createTicket(200L, "Computer problem", "", TicketPriority.MEDIUM);

        //Act siralanmish biletleri servisden aliriq
        List<Ticket> sortedTickets = ticketService.getTicketsSortedByCreatedAt();

        // Assert: butun biletleri qaytarmalidir.
        assertEquals(3, sortedTickets.size());

        // Her bilet ozunden evvel gelen biletden teze olmalidir.
        for (int i = 1; i < sortedTickets.size(); i++) {
            Ticket previous = sortedTickets.get(i - 1);
            Ticket current = sortedTickets.get(i);

            assertFalse(
                    current.getCreatedAt().isBefore(previous.getCreatedAt()),
                    "Biletlər köhnədən yeniyə sıralanmalıdır"
            );

        }


    }

    @Test
    void rejectsTransitionFromInProgressToOpen() {
        // Arrange: yeni bilet OPEN yaranir. Onu IN_PROGRESS edirik.
        Long id = 1001L;
        ticketService.createTicket(id, "Internet problem", "", TicketPriority.HIGH);
        ticketService.changeTicketStatus(id, TicketStatus.IN_PROGRESS);

        // Act + Assert: birbaşa OPEN kechende xeta gozleyirik.
        assertThrows(
                IllegalStateException.class,
                () -> ticketService.changeTicketStatus(id, TicketStatus.OPEN)
        );

        // Assert: ugursuz alinsa bele status deyishmemelidir.
        assertEquals(TicketStatus.IN_PROGRESS, ticketService.getTicketById(id).getStatus());
    }
// Movcud olmayan ticketi silmek -> TicketNotFoundException
    @Test
    void throwsWhenDeletingMissingTicket() {
        Long missingId = 99999L;

        assertThrows(
                TicketNotFoundException.class,
                () -> ticketService.deleteTicket(missingId)
        );
    }
// Movcud olmayan ticketi update elemek -> TicketNotFoundException
    @Test
    void throwsWhenUpdatingMissingTicket() {
        Long missingId = 99999L;

        assertThrows(
                TicketNotFoundException.class,
                () -> ticketService.updateTicket(
                        missingId,
                        "Updated title",
                        "Updated description",
                        TicketPriority.HIGH
                )
        );
    }
// updateTicket boş title ilə → IllegalArgumentException.
    @Test
    void rejectsUpdateWithBlankTitle() {
        // Burda evvelce duzgun melumatlarla bir ticket yaradiriq ki,
        // sonra hemin ticketi bosh bashliqla update etmeyi yoxlaya bilek.
        Long id = 1001L;
        ticketService.createTicket(
                id,
                "Internet problem",
                "Router is offline",
                TicketPriority.HIGH
        );

        // Indi bashliq uchun sadece boshluq veririk. ID movcuddur ve
        // priority duzgundur. Ona gore bosh bashliga gore
        // IllegalArgumentException atilmagini gozleyirik.
        assertThrows(
                IllegalArgumentException.class,
                () -> ticketService.updateTicket(
                        id,
                        "   ",
                        "Updated description",
                        TicketPriority.LOW
                )
        );

        // Sual yarana biler ki, xeta atildisa, niye field-leri bir de yoxlayiriq?
        // Metod evvel priority-ni deyishib sonra xeta ata biler.
        // Ona gore ticketi yeniden oxuyuruq ve bashliq, description,
        // priority-nin evvelki kimi qaldigini yoxlayiriq.
        Ticket ticket = ticketService.getTicketById(id);
        assertEquals("Internet problem", ticket.getTitle());
        assertEquals("Router is offline", ticket.getDescription());
        assertEquals(TicketPriority.HIGH, ticket.getPriority());
    }

    @Test
    void trimsTitleAndStoresNullDescriptionAsEmptyString() {
        // Burda bashligin evvelinde ve sonunda qesden boshluq qoyuruq.
        // Description uchun null veririk ki, nece saxlandigini yoxlayaq.
        Ticket ticket = ticketService.createTicket(
                1001L,
                "  Internet problem  ",
                null,
                TicketPriority.HIGH
        );

        // trim() kenardaki boshluqlari silir. Sozlerin arasindaki boshluq qalir.
        assertEquals("Internet problem", ticket.getTitle());

        // null description bosh String kimi saxlanmalidir.
        assertEquals("", ticket.getDescription());
    }

    @Test
    void ticketNotFoundTest() {
        // Service boshdur. Bu ID ile axtaranda ticket tapilmamalidir.
        assertThrows(
                TicketNotFoundException.class,
                () -> ticketService.getTicketById(99999L)
        );
    }


}
