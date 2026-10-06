// Barcode Scanner Handler
// Supports:
// 1. Camera-based optical scanning (via Html5Qrcode library)
// 2. Hardware USB / Bluetooth Barcode Scanners (keyboard wedge emulation)
// 3. Fallback manual barcode input

class BarcodeScannerController {
    constructor(readerElementId, onScanSuccessCallback) {
        this.readerElementId = readerElementId;
        this.onScanSuccess = onScanSuccessCallback;
        this.html5QrCode = null;
        this.isScanning = false;
        this.hardwareBuffer = '';
        this.lastKeyTime = 0;
        this.initHardwareScannerListener();
    }

    // Hardware USB/Bluetooth Barcode Scanner listener
    // Handheld barcode scanners emulate rapid keystrokes (< 50ms per char) followed by Enter (Key code 13)
    initHardwareScannerListener() {
        window.addEventListener('keydown', (e) => {
            // Ignore if user is intentionally typing into a regular text input other than a barcode field
            const activeTag = document.activeElement ? document.activeElement.tagName.toLowerCase() : '';
            const activeType = document.activeElement ? document.activeElement.type : '';
            const isBarcodeField = document.activeElement && document.activeElement.classList.contains('barcode-input-field');

            if (activeTag === 'textarea' || (activeTag === 'input' && activeType !== 'text' && !isBarcodeField)) {
                return;
            }

            const currentTime = Date.now();
            const timeDiff = currentTime - this.lastKeyTime;

            if (e.key === 'Enter') {
                if (this.hardwareBuffer.length >= 3 && timeDiff < 150) {
                    const scannedBarcode = this.hardwareBuffer.trim();
                    this.hardwareBuffer = '';
                    console.log('Hardware barcode scanned:', scannedBarcode);
                    if (this.onScanSuccess) {
                        this.onScanSuccess(scannedBarcode);
                    }
                    e.preventDefault();
                    return;
                }
                this.hardwareBuffer = '';
            } else if (e.key.length === 1) {
                if (timeDiff > 200) {
                    this.hardwareBuffer = ''; // reset buffer if human typing slowly
                }
                this.hardwareBuffer += e.key;
                this.lastKeyTime = currentTime;
            }
        });
    }

    // Camera optical scanner start
    async startCamera(cameraContainerId = this.readerElementId) {
        if (typeof Html5Qrcode === 'undefined') {
            showToast('Camera scanner library is not loaded. Please use manual entry.', 'warning');
            return;
        }

        try {
            if (this.html5QrCode && this.isScanning) {
                await this.stopCamera();
            }

            this.html5QrCode = new Html5Qrcode(cameraContainerId);
            const config = {
                fps: 10,
                qrbox: { width: 280, height: 180 },
                aspectRatio: 1.777778
            };

            await this.html5QrCode.start(
                { facingMode: 'environment' },
                config,
                (decodedText) => {
                    console.log('Camera Scanned text:', decodedText);
                    if (this.onScanSuccess) {
                        this.onScanSuccess(decodedText);
                    }
                    // Audio beep feedback
                    this.playBeep();
                },
                (errorMessage) => {
                    // ignore frame-by-frame scanning attempts
                }
            );

            this.isScanning = true;
            showToast('Camera barcode scanner active. Point at barcode.', 'info');
        } catch (err) {
            console.warn('Camera start error:', err);
            showToast('Could not access camera: ' + (err.message || 'Permission denied or not available. Use manual entry.'), 'warning');
            this.isScanning = false;
        }
    }

    async stopCamera() {
        if (this.html5QrCode && this.isScanning) {
            try {
                await this.html5QrCode.stop();
                this.html5QrCode.clear();
            } catch (err) {
                console.error('Error stopping scanner:', err);
            } finally {
                this.isScanning = false;
            }
        }
    }

    playBeep() {
        try {
            const ctx = new (window.AudioContext || window.webkitAudioContext)();
            const osc = ctx.createOscillator();
            const gain = ctx.createGain();
            osc.connect(gain);
            gain.connect(ctx.destination);
            osc.type = 'sine';
            osc.frequency.value = 1200;
            gain.gain.setValueAtTime(0.1, ctx.currentTime);
            osc.start();
            osc.stop(ctx.currentTime + 0.12);
        } catch (e) {
            // audio context may require user interaction
        }
    }
}
