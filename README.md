POKEDEX PROJECT

This repository is for the group Pokedex Project. 

A Java command-line application for searching the original 151 Pokémon, tracking seen/caught status, and managing trainer parties using MySQL.

Requirements

JDK 17 // MySQL 8.0.16 or newer // The included JDBC driver in lib

Setup

Clone the repository:
git clone https://github.com/jepache5/PokedexProject.git
cd PokedexProject

Open MySQL from the project directory:
mysql -u root -p

Create and populate a fresh database:
SOURCE create_tables.sql;
SOURCE seed_kanto_151.sql;
EXIT;

Use the full seed above. Do not also load seed_prototype.sql or import the seed into an already populated database.

Copy db.properties.example to db.properties. Enter your MySQL credentials:

db.url=jdbc:mysql://localhost:3306/PokeTracker?characterEncoding=UTF-8
db.user=your_username
db.password=your_password

Compile and Run

Run these commands from the project directory.

Compile:

javac -cp "lib/*" *.java

Run on macOS/Linux:

java -cp ".:lib/*" Main

Run on Windows:

java -cp ".;lib/*" Main

Usage

Follow the numbered menus to search Pokémon, update seen/caught status, create a trainer, and manage a party.

Mark a Pokémon as caught before adding it to a party. Parties support up to six Pokémon, each with up to four moves. Assign moves through the party management menu.
