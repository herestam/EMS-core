.PHONY: all clean compile test package run help

MAVEN ?= mvn

all: compile

compile:
	$(MAVEN) compile

test:
	$(MAVEN) test

package:
	$(MAVEN) package

run:
	$(MAVEN) exec:java -Dexec.mainClass="system.main.Main"

clean:
	$(MAVEN) clean

help:
	@echo "Available targets:"
	@echo "  compile   Compile the project"
	@echo "  test      Run tests"
	@echo "  package   Package the project"
	@echo "  run       Run the main class (system.main.Main)"
	@echo "  clean     Clean the build output"
	@echo "  help      Show this help"
