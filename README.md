# weird-db-app
infom db app bs

we use java for the dbms  
we use a mysql script to make up fake data for each of us  
we use ai to generate the reports  
we use idk

## Database Config

To keep database credentials secure and avoid hardcoding passwords in the repository, this project reads the MySQL password from an environment variable (`DB_PASSWORD`) using `System.getenv("DB_PASSWORD")`.

### How to Run Locally (IntelliJ IDEA)
1. Ensure MySQL Server is running on `localhost:3306`. The schema name should be inputted into code.
2. In IntelliJ IDEA, open the **Run/Debug Configurations** dropdown at the top right and select **Edit Configurations...**.
3. Click new and add `Application`
4. In the **Environment variables** field, add:
   ```text
   DB_PASSWORD=your_mysql_password
   ```
5. Click **Apply**, then **OK**, and run the project.
