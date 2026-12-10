# Dockerfile du TP5 : image Java + copie du .jar + commande de lancement
# (image recuperee via le miroir Google de Docker Hub, bloque sur mon reseau)
FROM mirror.gcr.io/library/eclipse-temurin:25-jre
COPY ./target/VulnerabiliteService-0.0.1-SNAPSHOT.jar VulnerabiliteService-0.0.1-SNAPSHOT.jar
CMD ["java", "-jar", "VulnerabiliteService-0.0.1-SNAPSHOT.jar"]
