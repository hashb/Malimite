VERSION ?= $(shell git describe --tags --abbrev=0 2>/dev/null || echo "1.0")
VERSION_DASHED := $(subst .,-,$(VERSION))
JAR_NAME   := Malimite$(VERSION_DASHED).jar
ZIP_NAME   := Malimite$(VERSION_DASHED).zip
RELEASE_DIR := release

.PHONY: all build release clean tag

all: build

build:
	mvn -q package -DskipTests

release: build
	rm -rf $(RELEASE_DIR)
	mkdir -p $(RELEASE_DIR)
	cp target/malimite-*-SNAPSHOT.jar $(RELEASE_DIR)/$(JAR_NAME) 2>/dev/null || \
		cp target/malimite-*.jar $(RELEASE_DIR)/$(JAR_NAME)
	cp -r DecompilerBridge $(RELEASE_DIR)/DecompilerBridge
	cd $(RELEASE_DIR) && zip -r ../$(ZIP_NAME) $(JAR_NAME) DecompilerBridge
	rm -rf $(RELEASE_DIR)
	@echo ""
	@echo "Release artifact: $(ZIP_NAME)"
	@sha256sum $(ZIP_NAME) 2>/dev/null || shasum -a 256 $(ZIP_NAME)

tag:
	@read -p "New version (current: $(VERSION)): " v; \
	git tag -a "$$v" -m "Release $$v"; \
	echo "Tagged $$v — run 'git push origin $$v' to push"

clean:
	mvn -q clean
	rm -f Malimite*.zip
