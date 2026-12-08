JAVA = java
JAVAC = javac

SRC_DIR = src/main/java
BUILD_DIR = target/classes
LIB_DIR = lib

MAIN_CLASS = ca.umanitoba.cs.thannio.Main
PREPARE_CLASS = ca.umanitoba.cs.thannio.DataPreparation

CLASSPATH = $(BUILD_DIR):$(LIB_DIR)/*
JAVA_FLAGS = --enable-native-access=ALL-UNNAMED
SOURCES = $(shell find $(SRC_DIR) -name "*.java")

.PHONY: build run clean prepare

build:
	mkdir -p $(BUILD_DIR)
	$(JAVAC) --release 17 -cp "$(LIB_DIR)/*" -d $(BUILD_DIR) $(SOURCES)

run: build
	$(JAVA) $(JAVA_FLAGS) -cp "$(CLASSPATH)" $(MAIN_CLASS)

prepare: build
	$(JAVA) $(JAVA_FLAGS) -cp "$(CLASSPATH)" $(PREPARE_CLASS)

clean:
	rm -rf target
