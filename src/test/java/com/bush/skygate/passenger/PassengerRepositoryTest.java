package com.bush.skygate.passenger;

import com.bush.skygate.TestcontainersConfiguration;
import com.bush.skygate.booking.Booking;
import com.bush.skygate.booking.BookingFixtures;
import com.bush.skygate.flight.Flight;
import com.bush.skygate.flight.FlightFixtures;
import com.bush.skygate.person.DocumentType;
import com.bush.skygate.person.Gender;
import com.bush.skygate.person.Person;
import org.hibernate.SessionFactory;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static com.bush.skygate.booking.BookingFixtures.createNewBooking;
import static com.bush.skygate.flight.FlightFixtures.createNewFlight;
import static com.bush.skygate.passenger.PassengerFixtures.*;
import static com.bush.skygate.person.fixtures.PersonFixtures.*;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import(TestcontainersConfiguration.class)
class PassengerRepositoryTest {

    @Autowired
    private PassengerRepository passengerRepository;
    @Autowired
    private TestEntityManager entityManager;

    @Test
    void startsWithEmptyTable() {
        assertThat(passengerRepository.count()).isZero();
    }

    @Test
    void saveAdultPerson() {
        TestData data = persistTestData();

        Passenger passenger = new Passenger(
                data.flight,
                data.person,
                data.booking,
                PassengerFixtures.TICKET_NUMBER,
                PassengerFixtures.PASSENGER_TYPE_ADULT,
                null,
                PassengerFixtures.CABIN_CLASS_ECONOMY
        );

        Passenger saved = passengerRepository.saveAndFlush(passenger);
        assertThat(saved.getId()).isNotNull();
    }


    @Test
    void savePassenger_throwsDataIntegrityViolationException_whenTicketNumberAlreadyExists(){
        TestData data = persistTestData();
        entityManager.persistAndFlush(new Passenger(
                        data.flight,
                        data.person,
                        data.booking,
                        PassengerFixtures.TICKET_NUMBER,
                        PassengerFixtures.PASSENGER_TYPE_ADULT,
                        null,
                        PassengerFixtures.CABIN_CLASS_ECONOMY));

        Person secondPerson = entityManager.persist(createNewPersonTemplate(
                "Anna", "Nowak", LocalDate.of(1998, 5, 20), Gender.F,
                "POL", DocumentType.PASSPORT, "POL", LocalDate.of(2031, 1, 15)));

        Passenger duplicate = new Passenger(
                data.flight,
                secondPerson,
                data.booking,
                PassengerFixtures.TICKET_NUMBER,
                PassengerFixtures.PASSENGER_TYPE_ADULT,
                null,
                PassengerFixtures.CABIN_CLASS_ECONOMY
        );

        assertThatThrownBy(() -> passengerRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class)
                .cause()
                .isInstanceOfSatisfying(ConstraintViolationException.class, e ->
                        assertThat(e.getConstraintName()).isEqualTo("passenger_ticket_number_key"));
    }

    @Test
    void savePassenger_throwsDataIntegrityViolationException_whenAddSamePersonTwiceToFlight(){
        TestData data = persistTestData();
        entityManager.persist(new Passenger(
                data.flight,
                data.person,
                data.booking,
                "0801234567932",
                PassengerType.ADT,
                null,
                CabinClass.ECONOMY
                ));

        Passenger secondPassenger = new Passenger(
                data.flight,
                data.person,
                data.booking,
                PassengerFixtures.TICKET_NUMBER,
                PassengerFixtures.PASSENGER_TYPE_ADULT,
                null,
                PassengerFixtures.CABIN_CLASS_ECONOMY
        );

        assertThatThrownBy(() -> passengerRepository.saveAndFlush(secondPassenger))
                .isInstanceOf(DataIntegrityViolationException.class)
                .cause()
                .isInstanceOfSatisfying(ConstraintViolationException.class, e ->
                        assertThat(e.getConstraintName()).isEqualTo("uq_passenger_flight_person"));
    }

    @Test
    void savePerson_samePersonTwoDifferentFlight(){
    Flight firstFlight = entityManager.persist(createNewFlight());
    Flight secondFlight = entityManager.persist(new Flight(
            "POP321",
            "ORG",
            "DES",
            FlightFixtures.CAPACITY,
            FlightFixtures.SCHEDULED_DEPARTURE_DATE,
            FlightFixtures.ESTIMATED_DEPARTURE_DATE,
            FlightFixtures.GATE_NUMBER,
            null,
            null));

    Person person = entityManager.persist(createNewPerson());
    Booking firstFlightBooking = entityManager.persist(createNewBooking());
    Booking secondFlightBooking = entityManager.persist(new Booking(
            BookingFixtures.CHANNEL,
            BookingFixtures.CONTACT_NAME,
            BookingFixtures.EMAIL,
            BookingFixtures.CONTACT_PHONE,
            BookingFixtures.BOOKING_LANGUAGE,
            "GG2XKM"
    ));

    Passenger firstFlightPassenger = new Passenger(firstFlight, person, firstFlightBooking, "0801234567890", PassengerType.ADT, null, CabinClass.ECONOMY);
    Passenger secondFlightPassenger = new Passenger(secondFlight, person, secondFlightBooking, "0801234567812", PassengerType.ADT, null, CabinClass.ECONOMY);

    Passenger firstPassengerSaved = passengerRepository.saveAndFlush(firstFlightPassenger);
    Passenger secondPassengerSaved = passengerRepository.saveAndFlush(secondFlightPassenger);

    assertThat(firstPassengerSaved.getId()).isNotNull();
    assertThat(secondPassengerSaved.getId()).isNotNull();
    }

    @Test
    void savePerson_infantWithAccompanyingPassenger(){
        TestData data = persistTestData();
        Passenger accompanyingPassenger = entityManager.persist(new Passenger(
                data.flight,
                data.person,
                data.booking,
                "0801234567932",
                PassengerType.ADT,
                null,
                CabinClass.ECONOMY
        ));
        Person infantPerson = entityManager.persist(createNewInfantPerson());

        Passenger infantPassenger = new Passenger(data.flight, infantPerson, data.booking, "0801234567890", PassengerType.INF, accompanyingPassenger, CabinClass.ECONOMY);
        Passenger saved = passengerRepository.saveAndFlush(infantPassenger);
        assertThat(saved.getId()).isNotNull();
    }

    @Test
    void savePerson_throwsDataIntegrityViolationException_whenInfantWithoutAccompanyingPassenger(){
        TestData data = persistTestData();
        Passenger accompanyingPassenger = entityManager.persist(new Passenger(
                data.flight,
                data.person,
                data.booking,
                "0801234567932",
                PassengerType.ADT,
                null,
                CabinClass.ECONOMY
        ));
        Person infantPerson = entityManager.persist(createNewInfantPerson());

        Passenger infantPassenger = new Passenger(data.flight, infantPerson, data.booking, "0801234567890", PassengerType.INF, accompanyingPassenger, CabinClass.ECONOMY);
        ReflectionTestUtils.setField(infantPassenger, "accompanyingPassenger", null);
        assertThatThrownBy(() -> passengerRepository.saveAndFlush(infantPassenger))
                .isInstanceOf(DataIntegrityViolationException.class)
                .cause()
                .isInstanceOfSatisfying(ConstraintViolationException.class, e ->
                        assertThat(e.getConstraintName()).isEqualTo("chk_inf_have_adult"));

    }

    @Test
    void savePerson_throwsDataIntegrityViolationException_whenAccompanyingPassengerHaveTwoInfant(){
        TestData data = persistTestData();
        Passenger accompanyingPassenger = entityManager.persist(new Passenger(
                data.flight,
                data.person,
                data.booking,
                "0801234567932",
                PassengerType.ADT,
                null,
                CabinClass.ECONOMY
        ));
        Person firstInfantPerson = entityManager.persist(createNewInfantPerson());

        Person secondInfantPerson = entityManager.persist(entityManager.persist(new Person(
                "Adam",
                "Kowalski",
                LocalDate.of(2026, 3, 1),
                Gender.M,
                "POL",
                DocumentType.PASSPORT,
                "POL",
                LocalDate.of(2031, 6, 30),
                "d".repeat(64),
                "aW5mYW50LWNpcGhlcnRleHQ=",
                "001")));

        Passenger firstInfantPassenger = new Passenger(data.flight, firstInfantPerson, data.booking, "0801234567890", PassengerType.INF, accompanyingPassenger, CabinClass.ECONOMY);
        entityManager.persistAndFlush(firstInfantPassenger);

        Passenger secondInfantPassenger = new Passenger(data.flight, secondInfantPerson, data.booking, "0801234567812", PassengerType.INF, accompanyingPassenger, CabinClass.ECONOMY);

        assertThatThrownBy(() -> passengerRepository.saveAndFlush(secondInfantPassenger))
                .isInstanceOf(DataIntegrityViolationException.class)
                .cause()
                .isInstanceOfSatisfying(ConstraintViolationException.class, e ->
                        assertThat(e.getConstraintName()).isEqualTo("uq_passenger_accompanying"));

    }

    @ParameterizedTest
    @CsvSource({
            "ECONOMY, Y",
            "PREMIUM_ECONOMY, W",
            "BUSINESS, C",
            "FIRST, F"})
    void savePerson_storesCabinClassAsCode(CabinClass cabinClass, String code){
        TestData data = persistTestData();
        Passenger passenger = new Passenger(
                data.flight,
                data.person,
                data.booking,
                TICKET_NUMBER,
                PassengerType.ADT,
                null,
                cabinClass
        );

        Passenger saved = passengerRepository.saveAndFlush(passenger);
        Object stored = entityManager.getEntityManager()
                .createNativeQuery("SELECT cabin_class FROM passenger WHERE id = :id")
                .setParameter("id", saved.getId())
                .getSingleResult();

        assertThat(stored.toString()).isEqualTo(code);

    }

    @Test
    void findDetailByPublicId_loadsRelationsInSingleQuery(){
        TestData data = persistTestData();
        Passenger saved = entityManager.persist(new Passenger(
                data.flight,
                data.person,
                data.booking,
                TICKET_NUMBER,
                PASSENGER_TYPE_ADULT,
                null,
                CABIN_CLASS_ECONOMY
        ));
        entityManager.flush();
        entityManager.clear();

        Statistics stats = entityManager.getEntityManager()
                .getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
        stats.clear();

        Passenger found = passengerRepository.findDetailByPublicId(saved.getPublicId())
                .orElseThrow();

        found.getFlight().getDestination();
        found.getBooking().getBookingReference();
        found.getPerson().getGender();

        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);

    }

    private record TestData(Flight flight, Person person, Booking booking){}

    private TestData persistTestData(){
        return new TestData(entityManager.persist(createNewFlight()),
                            entityManager.persist(createNewPerson()),
                            entityManager.persist(createNewBooking()));
    }
}
