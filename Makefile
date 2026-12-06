GRADLE ?= ./gradlew

.PHONY: build test

build:
	$(GRADLE) bootJar

test:
	$(GRADLE) test
