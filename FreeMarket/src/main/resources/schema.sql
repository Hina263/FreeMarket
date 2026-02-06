spring.application.name=FreeMarket

# ============================
# PostgreSQL
# ============================
spring.datasource.url=jdbc:postgresql://localhost:5432/FreeMarket_db
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

# ============================
# JPA / Hibernate
# ============================
# ※ A案はエンティティの @Table(name="items") を信じて、DDL 自動生成を有効化
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# ============================
# Cloudinary
# ============================
cloudinary.cloud-name=dj2zmjf6a
cloudinary.api-key=439531565812188
cloudinary.api-secret=mJtHrQyZwF69mOwahmT1koaGAmw

