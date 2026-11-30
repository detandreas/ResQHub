# ResQHub
Disaster Management System

## Folder Structure

```
ResQHub/
├── pom.xml                         # Maven build (packages the .war)
├── Dockerfile                      # Tomcat image for local runs
├── compose.yaml                    # Runs Tomcat only (DB is the university's)
└── src/
    └── main/
        ├── java/                   # All Java source (.java) goes here
        │   └── resqhub/
        │       └── controllers/    #   Servlets, e.g. HelloServlet.java
        ├── resources/              # Config on the classpath
        │   └── db.properties       # University DB connection (not committed)
        └── webapp/
            ├── WEB-INF/
            │   └── web.xml         # Servlet mappings / deployment descriptor
            └── resqhub/            # All front-end files go here
                ├── *.jsp           #   JSP pages, e.g. hello.jsp
                ├── css/            #   Stylesheets
                ├── js/             #   Client-side scripts
                ├── images/         #   Photos
                └── icons/          #   Icons
```

- **`src/main/java/`** — every `.java` file (servlets, models, DAOs, utilities), organised in the packages `resqhub/controllers/`, `resqhub/dao/` and `resqhub/models/`.
- **`src/main/webapp/resqhub/`** — ever:wy page and static asset: `.jsp` files plus the `css/`, `js/`, `images/` and `icons/` folders.

## Prerequisites
- Download the `docker desktop app`
- Create `db.properties` file

## Workflow

### A. Implement your changes

- Write slop code :)
- If you have a container running:
```
docker compose down
```

### B. Test locally

1. Open Docker Desktop.
2. In the terminal:

   ```bash
   docker compose up -d --build
   ```

3. Open the web app: <http://localhost:8080/ismgroup35/resqhub/hello>

   You should see 4 lines: Java, Server, MySQL 5.6.21-log and the MySQL driver. Don't continue until this works.
   You can stop here. Open a PR and i will sync with the server.

### C. Make the upload folder

4. In the terminal:

   ```bash
   rm -rf ~/Desktop/ismgroup35
   docker compose cp web:/opt/tomcat/webapps/ismgroup35 ~/Desktop/
   rm -rf ~/Desktop/ismgroup35/META-INF
   ```

### D. Upload to the server

5. `Desktop/ismgroup35/resqhub` → `ismgroup35/resqhub`
6. `Desktop/ismgroup35/WEB-INF/classes/resqhub` → `ismgroup35/WEB-INF/classes/resqhub`
7. `Desktop/ismgroup35/WEB-INF/web.xml` → `ismgroup35/WEB-INF/web.xml`

### E. View the web app

8. Open <http://ism.dmst.aueb.gr/ismgroup35/resqhub/hello>
