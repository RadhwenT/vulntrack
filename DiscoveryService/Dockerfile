# Dockerfile du TP5 : image Java + copie du .jar + commande de lancement
# (image recuperee via le miroir Google de Docker Hub, bloque sur mon reseau)
FROM mirror.gcr.io/library/eclipse-temurin:25-jre
COPY ./target/DiscoveryService-0.0.1-SNAPSHOT.jar DiscoveryService-0.0.1-SNAPSHOT.jar
CMD ["java", "-jar", "DiscoveryService-0.0.1-SNAPSHOT.jar"]
