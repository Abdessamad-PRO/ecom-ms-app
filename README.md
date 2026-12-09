# E-Commerce Microservices Application

Application e-commerce basée sur une architecture de microservices Spring Boot avec Spring Cloud.

## Table des matières

- [Architecture Globale](#architecture-globale)
- [Technologies Utilisées](#technologies-utilisees)
- [Structure du Projet](#structure-du-projet)
- [Services](#services)
- [Installation et Démarrage](#installation-et-demarrage)
- [Diagrammes](#diagrammes)

---

## Architecture Globale

L'application est construite selon une architecture de microservices avec les composants suivants:

![Architecture](imgs/architecture.png)

### Composants Infrastructure

- **Discovery Service (Eureka)**: Service de découverte pour l'enregistrement et la localisation des microservices
- **Config Service**: Service de configuration centralisée basé sur un repository Git
- **Gateway Service**: API Gateway pour le routage et l'équilibrage de charge

### Composants Métier

- **Customer Service**: Gestion des clients
- **Inventory Service**: Gestion des produits et du stock
- **Billing Service**: Gestion des factures avec communication inter-services

---

## Technologies Utilisées

- **Java 21**: Langage de programmation
- **Spring Boot 4.1.2**: Framework d'application
- **Spring Cloud 2025.1.4**: Framework pour microservices
- **Spring Cloud Netflix Eureka**: Service Discovery
- **Spring Cloud Config**: Configuration centralisée
- **Spring Cloud Gateway**: API Gateway
- **Spring Cloud OpenFeign**: Communication REST déclarative
- **Resilience4j**: Circuit Breaker pour la résilience
- **Spring Data JPA**: Accès aux données
- **H2 Database**: Base de données en mémoire
- **Lombok**: Réduction du code boilerplate
- **Maven**: Gestion des dépendances

---

## Structure du Projet

```
ecom-ms-app/
├── billing-service/          # Service de facturation
├── customer-service/         # Service client
├── inventory-service/        # Service inventaire
├── discovery-service/        # Service de découverte (Eureka)
├── config-service/           # Service de configuration
├── config-repo/              # Repository Git des configurations
├── gateway-service/          # API Gateway
├── imgs/                     # Diagrammes
└── pom.xml                   # POM parent
```

---

## Services

### 1. Discovery Service (Eureka Server)

**Port**: 8761

Service de registre qui permet aux microservices de s'enregistrer et de se découvrir mutuellement.

**Configuration principale**:
```properties
spring.application.name=discovery-service
server.port=8761
eureka.client.fetch-registry=false
eureka.client.register-with-eureka=false
```

**Dépendances**:
- `spring-cloud-starter-netflix-eureka-server`

---

### 2. Config Service

**Port**: 9999

Service de configuration centralisée qui récupère les configurations depuis un repository Git.

**Configuration principale**:
```properties
spring.application.name=config-service
server.port=9999
spring.cloud.config.server.git.uri=https://github.com/Abdessamad-PRO/config-repo
```

**Dépendances**:
- `spring-cloud-config-server`
- `spring-cloud-starter-netflix-eureka-client`

---

### 3. Gateway Service

**Port**: 8888

API Gateway qui route les requêtes vers les différents services métier et assure l'équilibrage de charge.

**Configuration principale**:
```properties
spring.application.name=gateway-service
server.port=8888
spring.cloud.discovery.enabled=true
```

**Dépendances**:
- `spring-cloud-starter-gateway-server-webflux`
- `spring-cloud-starter-netflix-eureka-client`

---

### 4. Customer Service

**Port**: 8081

Service de gestion des clients.

#### Entité

![Customer Service Class Diagram](imgs/class-customer-service.png)

```java
@Entity
@NoArgsConstructor @AllArgsConstructor @Getter @Setter @Builder
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
}
```

#### Repository

```java
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
```

#### Configuration

```properties
spring.application.name=customer-service
server.port=8081
spring.config.import=optional:configserver:http://localhost:9999
```

**Dépendances**:
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-data-rest`
- `spring-cloud-starter-config`
- `spring-cloud-starter-netflix-eureka-client`
- `h2`

---

### 5. Inventory Service

**Port**: 8082

Service de gestion des produits et du stock.

#### Entité

![Inventory Service Class Diagram](imgs/class-inventory-service.png)

```java
@Entity
@NoArgsConstructor @AllArgsConstructor @Getter @Setter @Builder @ToString
public class Product {
    @Id
    private String id;
    private String name;
    private double price;
    private int quantity;
}
```

#### Repository

```java
public interface ProductRepository extends JpaRepository<Product, String> {
}
```

#### Configuration

```properties
spring.application.name=inventory-service
server.port=8082
spring.config.import=optional:configserver:http://localhost:9999
```

**Dépendances**:
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-data-rest`
- `spring-cloud-starter-config`
- `spring-cloud-starter-netflix-eureka-client`
- `h2`

---

### 6. Billing Service

**Port**: 8083

Service de facturation qui communique avec les services Customer et Inventory via OpenFeign.

#### Entités

![Billing Service Class Diagram](imgs/class-billing-service.png)

**Bill**:
```java
@Entity
@NoArgsConstructor @AllArgsConstructor @Getter @Setter @Builder
public class Bill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Date billingDate;
    private Long customerId;
    @OneToMany(mappedBy = "bill")
    private List<ProductItem> productItems = new ArrayList<>();
    @Transient private Customer customer;
}
```

**ProductItem**:
```java
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String productId;
    @ManyToOne
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Bill bill;
    private int quantity;
    private double unitPrice;
    @Transient
    private Product product;
}
```

#### Feign Clients

**CustomerServiceRestClient**:
```java
@FeignClient(name = "customer-service")
public interface CustomerServiceRestClient {
    @GetMapping("/customers/{id}")
    @CircuitBreaker(name="customer-service", fallbackMethod = "getDefaultCustomer")
    Customer findCustomerById(@PathVariable("id") Long id);

    @GetMapping("/customers")
    @CircuitBreaker(name = "customer-service", fallbackMethod = "getDefaultCustomers")
    PagedModel<Customer> getAllCustomers();

    default Customer getDefaultCustomer(Long id, Exception exception){
        Customer customer = new Customer();
        customer.setId(id);
        customer.setName("default customer name");
        customer.setEmail("default@gmail.com");
        return customer;
    }
}
```

**InventoryServiceRestClient**:
```java
@FeignClient(name = "inventory-service")
public interface InventoryServiceRestClient {
    @GetMapping("/products/{id}")
    @CircuitBreaker(name="inv-service",fallbackMethod = "getDefaultProduct")
    Product getProductById(@PathVariable("id") String id);

    default Product getDefaultProduct(String id, Exception e) {
        Product product = new Product();
        product.setId(id);
        product.setName("default product name");
        product.setPrice(0.0);
        product.setQuantity(0);
        return product;
    }
}
```

#### REST Controller

```java
@RestController
@RequestMapping("/api")
public class BillRestController {
    @Autowired
    private BillRepository billRepository;
    @Autowired
    private ProductItemRepository productItemRepository;
    @Autowired
    private CustomerServiceRestClient customerServiceRestClient;
    @Autowired
    private InventoryServiceRestClient inventoryServiceRestClient;

    @GetMapping(path = "/bills/{id}")
    public Bill getBill(@PathVariable("id") Long id){
        Bill bill = billRepository.findById(id).get();
        bill.setCustomer(customerServiceRestClient.findCustomerById(bill.getCustomerId()));
        bill.getProductItems().forEach(productItem -> {
            productItem.setProduct(inventoryServiceRestClient.getProductById(productItem.getProductId()));
        });
        return bill;
    }
}
```

#### Configuration

```properties
spring.application.name=billing-service
server.port=8083
spring.config.import=optional:configserver:http://localhost:9999
```

**Dépendances**:
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-data-rest`
- `spring-cloud-starter-config`
- `spring-cloud-starter-netflix-eureka-client`
- `spring-cloud-starter-openfeign`
- `spring-cloud-starter-circuitbreaker-resilience4j`
- `h2`

---

### 7. Config Repo

Repository Git contenant les fichiers de configuration pour chaque service et chaque environnement.

**Fichiers de configuration**:
- `application.properties`: Configuration globale
- `customer-service.properties`: Configuration spécifique Customer Service
- `customer-service-dev.properties`: Configuration environnement dev
- `customer-service-prod.properties`: Configuration environnement prod
- `inventory-service.properties`: Configuration spécifique Inventory Service
- `inventory-service-dev.properties`: Configuration environnement dev
- `inventory-service-prod.properties`: Configuration environnement prod
- `billing-service.properties`: Configuration spécifique Billing Service
- `billing-service-dev.properties`: Configuration environnement dev
- `billing-service-prod.properties`: Configuration environnement prod

**Configuration globale**:
```properties
global.params.p1=777
global.params.p2=555
spring.h2.console.enabled=true
spring.cloud.discovery.enabled=true
spring.cloud.config.enabled=true
management.endpoints.web.exposure.include=*
```

---

## Installation et Démarrage

### Prérequis

- Java 21 ou supérieur
- Maven 3.6+
- Git (pour Config Service)

### Ordre de démarrage des services

1. **Discovery Service** (Port 8761)
2. **Config Service** (Port 9999)
3. **Gateway Service** (Port 8888)
4. **Customer Service** (Port 8081)
5. **Inventory Service** (Port 8082)
6. **Billing Service** (Port 8083)

### Démarrage

Depuis la racine de chaque service:

```bash
cd billing-service
./mvnw spring-boot:run
```

Ou avec Maven installé:

```bash
cd billing-service
mvn spring-boot:run
```

### Accès aux services

- **Eureka Dashboard**: http://localhost:8761
- **Config Service**: http://localhost:9999
- **Gateway**: http://localhost:8888
- **Customer Service**: http://localhost:8081
- **Inventory Service**: http://localhost:8082
- **Billing Service**: http://localhost:8083
- **H2 Console** (pour chaque service): http://localhost:[port]/h2-console

### Endpoints REST

**Customer Service**:
- `GET /customers` - Liste tous les clients
- `GET /customers/{id}` - Récupère un client par ID

**Inventory Service**:
- `GET /products` - Liste tous les produits
- `GET /products/{id}` - Récupère un produit par ID

**Billing Service**:
- `GET /api/bills/{id}` - Récupère une facture avec détails client et produits

---

## Diagrammes

### Architecture Globale

![Architecture](imgs/architecture.png)

### Diagrammes de Classe

#### Customer Service

![Customer Service Class Diagram](imgs/class-customer-service.png)

#### Inventory Service

![Inventory Service Class Diagram](imgs/class-inventory-service.png)

#### Billing Service

![Billing Service Class Diagram](imgs/class-billing-service.png)

#### Infrastructure Services

![Infrastructure Services Class Diagram](imgs/class-infrastructure.png)

---

## Fonctionnalités Implémentées

### Service Discovery
- Enregistrement automatique des services
- Découverte dynamique des services
- Health checks

### Configuration Centralisée
- Configuration externalisée dans Git
- Gestion multi-environnements (dev, prod)
- Rechargement dynamique de la configuration

### Communication Inter-Services
- OpenFeign pour les appels REST déclaratifs
- Circuit Breaker avec Resilience4j
- Fallback methods pour la résilience

### API Gateway
- Routage des requêtes
- Load balancing côté client
- Service discovery intégré

### Persistance des Données
- Spring Data JPA
- Base de données H2 en mémoire
- Console H2 pour le debugging
