# Run in development mode:

1.Run backend server:
  1.1 Go to the backend directory and rename the .env.template file to .env
  1.2 complete the environment variables
  1.3 Create the database, go to command prompt in backend directory and run: docker compose up -d db
  1.4 Run mvnw.cmd spring-boot:run, if your on windows
      Run mvnw spring-boot:run, if your on Mac

2.Run frontend server:
  2.1 Go to the frontend directory and rename the .env.template file to .env
  2.2 complete the environment variables
  2.3 go to command prompt in frontend directory and run: npm i
  2.4 Run: npm run dev
  2.5 loggin with this admin user if u needed,
  email: pepe@test.com, password:1234

