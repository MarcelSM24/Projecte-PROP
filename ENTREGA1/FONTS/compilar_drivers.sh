#!/bin/bash
# Script per compilar tots els drivers del projecte

echo "Compilant drivers del projecte GestioEnquestes..."
./gradlew compileJava

if [ $? -eq 0 ]; then
    echo "Compilacio completada amb exit."
    echo "Les classes compilades es troben a: build/classes/java/main"
else
    echo "Error en la compilacio."
    exit 1
fi

