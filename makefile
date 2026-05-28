.PHONY: build run test clean all verify

# Lightweight wrappers around Maven commands.
# No SDK/JDK download is performed by this Makefile.

build:
	mvn clean package

test:
	mvn test

run:
	cd main && mvn javafx:run

verify:
	mvn clean verify

clean:
	mvn clean

all: verify