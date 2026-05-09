Project Overview

ClickNBuy is a full-stack e-commerce web application developed using Java, Spring Boot, and Thymeleaf. The application allows users to register, log in, browse products, add products to cart, and place orders. It also provides separate functionalities for Admin and User roles.

Features
User Registration & Login
Product Browsing
Add to Cart
Order Placement
Admin Dashboard
Product Management
Cart Management
Responsive UI Design
Product Image Display
Technologies Used
Java
Spring Boot
Thymeleaf
HTML
CSS
Bootstrap
MySQL
Hibernate
Spring Data JPA
Maven
Modules
User Module
Register/Login
Browse Products
Add to Cart
Place Orders
Admin Module
Add Products
Update/Delete Products
Manage Orders
Manage Users
Project Structure
src/
 ├── controller/
 ├── service/
 ├── repository/
 ├── entity/
 ├── templates/
 ├── static/
How to Run the Project
1. Clone Repository
git clone https://github.com/bharathkumar-400/ClickNBuy-Ecommerce.git
2. Open Project

Open project in:

Eclipse
Spring Tool Suite (STS)
IntelliJ IDEA
3. Configure Database

Create MySQL database:

CREATE DATABASE clicknbuy;

Update application.properties:

spring.datasource.url=jdbc:mysql://localhost:3306/clicknbuy
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
4. Run Project

Run Spring Boot application.

Open browser:

http://localhost:8080
Learning Outcomes
Full Stack Web Development
Spring Boot MVC Architecture
Database Integration
CRUD Operations
Authentication & Authorization
Responsive UI Development
Future Enhancements
Payment Gateway Integration
Email Notifications
Product Search & Filter
Wishlist Functionality
REST API Integration
Author

Bharath Kumar
GitHub: bharathkumar-400
