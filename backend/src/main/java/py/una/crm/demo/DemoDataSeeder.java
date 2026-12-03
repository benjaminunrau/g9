package py.una.crm.demo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import py.una.crm.client.ClientEntity;
import py.una.crm.client.ClientRepository;
import py.una.crm.inquiry.InquiryEntity;
import py.una.crm.inquiry.InquiryRepository;
import py.una.crm.inquiry.InquiryStatus;
import py.una.crm.organization.OrganizationEntity;
import py.una.crm.organization.OrganizationRepository;
import py.una.crm.property.OperationType;
import py.una.crm.property.PropertyEntity;
import py.una.crm.property.PropertyRepository;
import py.una.crm.property.PropertyStatus;
import py.una.crm.property.PropertyType;
import py.una.crm.user.UserAccountEntity;
import py.una.crm.user.UserAccountRepository;
import py.una.crm.user.UserRole;

/**
 * Opt-in sample data (properties, clients, inquiries) for demos and manual testing.
 * Enabled with DEMO_DATA_ENABLED=true. Runs once: skipped if any property already exists.
 */
@Component
@Order(2)
public class DemoDataSeeder implements ApplicationRunner {

    private final boolean enabled;
    private final OrganizationRepository organizationRepository;
    private final UserAccountRepository userAccountRepository;
    private final PropertyRepository propertyRepository;
    private final ClientRepository clientRepository;
    private final InquiryRepository inquiryRepository;

    public DemoDataSeeder(
            @Value("${app.demo-data.enabled:false}") boolean enabled,
            OrganizationRepository organizationRepository,
            UserAccountRepository userAccountRepository,
            PropertyRepository propertyRepository,
            ClientRepository clientRepository,
            InquiryRepository inquiryRepository) {
        this.enabled = enabled;
        this.organizationRepository = organizationRepository;
        this.userAccountRepository = userAccountRepository;
        this.propertyRepository = propertyRepository;
        this.clientRepository = clientRepository;
        this.inquiryRepository = inquiryRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled || propertyRepository.count() > 0 || clientRepository.count() > 0) {
            return;
        }
        OrganizationEntity org = organizationRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("The seeded organization is missing"));
        List<UserAccountEntity> agents =
                userAccountRepository.findByRoleAndActiveTrueOrderByFullNameAsc(UserRole.AGENT);
        UserAccountEntity agent = agents.isEmpty() ? null : agents.get(0);

        List<PropertyEntity> p = new ArrayList<>();
        // title, type, operation, price, currency, city, status, description, assignedToAgent
        p.add(property(org, PropertyType.HOUSE, OperationType.SALE, "385000", "USD", "Asunción",
                PropertyStatus.AVAILABLE, "Casa moderna en Villa Morra",
                "Casa de 3 dormitorios con quincho, piscina y cochera para dos autos. Barrio cerrado.", agent));
        p.add(property(org, PropertyType.APARTMENT, OperationType.RENT, "850", "USD", "Asunción",
                PropertyStatus.AVAILABLE, "Departamento amoblado en Carmelitas",
                "2 dormitorios, balcón con vista, gimnasio y seguridad 24 hs en el edificio.", agent));
        p.add(property(org, PropertyType.LAND, OperationType.SALE, "120000", "USD", "Luque",
                PropertyStatus.AVAILABLE, "Terreno de 600 m² cerca del aeropuerto",
                "Terreno plano con todos los servicios, escritura al día, listo para construir.", agent));
        p.add(property(org, PropertyType.COMMERCIAL, OperationType.RENT, "2400", "USD", "San Lorenzo",
                PropertyStatus.RESERVED, "Local comercial sobre Ruta 2",
                "180 m² con depósito, estacionamiento propio y alto tránsito peatonal.", null));
        p.add(property(org, PropertyType.HOUSE, OperationType.SALE, "210000", "USD", "Lambaré",
                PropertyStatus.SOLD, "Dúplex familiar en Lambaré",
                "4 dormitorios, patio amplio y cocina integrada. Vendido en noviembre.", agent));
        p.add(property(org, PropertyType.APARTMENT, OperationType.SALE, "950000000", "PYG", "Encarnación",
                PropertyStatus.AVAILABLE, "Departamento frente a la costanera",
                "1 dormitorio con vista al río Paraná, ideal para inversión o vivienda.", null));
        p.add(property(org, PropertyType.HOUSE, OperationType.RENT, "1500", "USD", "Fernando de la Mora",
                PropertyStatus.RENTED, "Casa con jardín en Fernando de la Mora",
                "3 dormitorios, jardín y parrilla. Actualmente alquilada.", null));
        p.add(property(org, PropertyType.LAND, OperationType.SALE, "45000", "USD", "Areguá",
                PropertyStatus.AVAILABLE, "Lote con vista al lago Ypacaraí",
                "Terreno de 450 m² en zona residencial tranquila a minutos del centro.", agent));
        p.add(property(org, PropertyType.COMMERCIAL, OperationType.SALE, "540000", "USD", "Ciudad del Este",
                PropertyStatus.AVAILABLE, "Edificio comercial en zona céntrica",
                "3 plantas, 12 oficinas y planta baja con locales. Renta asegurada.", null));
        p.add(property(org, PropertyType.APARTMENT, OperationType.RENT, "620", "USD", "Asunción",
                PropertyStatus.AVAILABLE, "Monoambiente en el centro",
                "Ideal para estudiantes o profesionales. Cerca de la Facultad Politécnica y transporte.", null));
        propertyRepository.saveAll(p);

        List<ClientEntity> c = List.of(
                client(org, "María González", "maria.gonzalez@example.com", "+595 981 123 456",
                        "Busca casa para comprar, presupuesto hasta USD 400.000."),
                client(org, "Carlos Benítez", "carlos.benitez@example.com", "+595 982 234 567",
                        "Interesado en alquilar un departamento amoblado."),
                client(org, "Lucía Ferreira", "lucia.ferreira@example.com", null,
                        "Inversionista, prefiere terrenos."),
                client(org, "Roberto Villalba", null, "+595 983 345 678",
                        "Contacto solo por teléfono. Necesita local comercial."),
                client(org, "Ana Martínez", "ana.martinez@example.com", "+595 984 456 789", ""),
                client(org, "Diego Acosta", "diego.acosta@example.com", "+595 985 567 890",
                        "Primera vivienda, consulta por financiación."));
        clientRepository.saveAll(c);

        inquiryRepository.saveAll(List.of(
                inquiry(org, p.get(0), c.get(0), InquiryStatus.VISIT_SCHEDULED, "Visita el sábado a las 10:00."),
                inquiry(org, p.get(1), c.get(1), InquiryStatus.NEW, "Consultó por WhatsApp."),
                inquiry(org, p.get(2), c.get(2), InquiryStatus.CONTACTED, "Se enviaron planos y escritura."),
                inquiry(org, p.get(3), c.get(3), InquiryStatus.CONTACTED, "Reservado a la espera de contrato."),
                inquiry(org, p.get(4), c.get(0), InquiryStatus.CLOSED, "Operación concretada con otro cliente."),
                inquiry(org, p.get(5), c.get(5), InquiryStatus.NEW, "Pide información sobre financiación."),
                inquiry(org, p.get(7), c.get(2), InquiryStatus.NEW, ""),
                inquiry(org, p.get(9), c.get(4), InquiryStatus.NEW, "Quiere ver el lugar esta semana.")));
    }

    private PropertyEntity property(OrganizationEntity org, PropertyType type, OperationType op,
            String price, String currency, String city, PropertyStatus status,
            String title, String description, UserAccountEntity agent) {
        PropertyEntity entity = new PropertyEntity(UUID.randomUUID(), org, type, op,
                new BigDecimal(price), currency, city, title, description, status);
        if (agent != null) {
            entity.assignAgent(agent);
        }
        return entity;
    }

    private ClientEntity client(OrganizationEntity org, String name, String email, String phone, String notes) {
        return new ClientEntity(UUID.randomUUID(), org, name, email, phone, notes);
    }

    private InquiryEntity inquiry(OrganizationEntity org, PropertyEntity property, ClientEntity client,
            InquiryStatus status, String notes) {
        return new InquiryEntity(UUID.randomUUID(), org, property, client, status, notes);
    }
}
