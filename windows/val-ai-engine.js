
(function (root) {
    "use strict";

    const VAL3D = {
        name: "VAL 3D AI",
        version: "0.2.0",

        initialize() {
            const connected = !!(
                root.valAI &&
                typeof root.valAI.generateFromImage === "function"
            );

            return {
                success: true,
                engine: this.name,
                version: this.version,
                connected: connected
            };
        },

        async generateFromImage(filePath, description) {
            if (!root.valAI) {
                return {
                    success: false,
                    message: "Локальний AI-двигун ще не підключений."
                };
            }

            return root.valAI.generateFromImage({
                filePath,
                description: description || ""
            });
        },

        async generateFromText(description) {
            return {
                success: false,
                message: "Текстовий 3D-генератор ще розробляється.",
                input: description
            };
        }
    };

    root.VAL3D = VAL3D;

    if (typeof module !== "undefined") {
        module.exports = VAL3D;
    }
})(typeof window !== "undefined" ? window : globalThis);
