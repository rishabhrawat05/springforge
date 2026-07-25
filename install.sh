#!/usr/bin/env bash
set -e

REPO="rishabhrawat05/springforge"
INSTALL_DIR="$HOME/.springforge"

echo "Fetching latest SpringForge release..."
VERSION=$(curl -fsSL "https://api.github.com/repos/$REPO/releases/latest" | grep '"tag_name"' | sed -E 's/.*"v?([^"]+)".*/\1/')

if [ -z "$VERSION" ]; then
    echo "Could not determine latest version. Aborting."
    exit 1
fi

echo "Installing SpringForge CLI v$VERSION..."

ZIP_URL="https://github.com/$REPO/releases/download/v$VERSION/springforge-$VERSION.zip"
curl -fsSL "$ZIP_URL" -o /tmp/springforge.zip

rm -rf "$INSTALL_DIR"
mkdir -p "$INSTALL_DIR"
unzip -q /tmp/springforge.zip -d "$INSTALL_DIR"
chmod +x "$INSTALL_DIR"/springforge-$VERSION/bin/springforge

SHELL_RC="$HOME/.$(basename "$SHELL")rc"
LINE="export PATH=\"\$PATH:$INSTALL_DIR/springforge-$VERSION/bin\""

if ! grep -qF "$LINE" "$SHELL_RC" 2>/dev/null; then
    echo "$LINE" >> "$SHELL_RC"
    echo "Added to $SHELL_RC"
fi

echo ""
echo "Installed! Restart your terminal (or run: source $SHELL_RC)"
echo "Then try: springforge create myproject"