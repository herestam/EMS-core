MVN ?= mvn

.PHONY: build test run clean

build:
	$(MVN) clean package

test:
	$(MVN) test

run:
	$(MVN) exec:java

clean:
	$(MVN) clean