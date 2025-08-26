#!/bin/bash

# Prepare LinguaLink for public release
# This script removes sensitive information and prepares the project for open source

echo "🔧 Preparing LinguaLink for public release..."

# Remove sensitive files if they exist
if [ -f "gradle.properties" ]; then
    echo "⚠️  Removing gradle.properties with sensitive API keys..."
    rm gradle.properties
fi

if [ -f "app/google-services.json" ]; then
    echo "⚠️  Removing google-services.json with Firebase credentials..."
    rm app/google-services.json
fi

if [ -f "local.properties" ]; then
    echo "⚠️  Removing local.properties..."
    rm local.properties
fi

# Clean build directories
echo "🧹 Cleaning build directories..."
./gradlew clean 2>/dev/null || echo "Gradle clean failed (expected if no gradle.properties)"

# Remove generated files with sensitive data
if [ -d "app/build" ]; then
    echo "🗑️  Removing app/build directory..."
    rm -rf app/build
fi

if [ -d "build" ]; then
    echo "🗑️  Removing build directory..."
    rm -rf build
fi

if [ -d ".gradle" ]; then
    echo "🗑️  Removing .gradle directory..."
    rm -rf .gradle
fi

echo ""
echo "✅ Project prepared for public release!"
echo ""
echo "📋 Next steps:"
echo "1. Copy gradle.properties.template to gradle.properties"
echo "2. Copy app/google-services.json.template to app/google-services.json"
echo "3. Fill in your actual API keys and Firebase configuration"
echo "4. Read README.md for setup instructions"
echo ""
echo "🔐 Remember: Never commit gradle.properties or google-services.json to version control!"