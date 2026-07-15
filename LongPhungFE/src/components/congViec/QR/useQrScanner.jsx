import { useEffect, useRef } from "react";
import { Html5Qrcode } from "html5-qrcode";

const QR_ID = "qr-reader";

export const useQrScanner = ({ enabled, onScan }) => {
  const scannerRef = useRef(null);
  const lastScanRef = useRef(0);
  const onScanRef = useRef(onScan);
  const isStartingRef = useRef(false);

  onScanRef.current = onScan;

  const stopScanner = async () => {
    if (!scannerRef.current) return;

    try {
      await scannerRef.current.stop();
      await scannerRef.current.clear();
    } catch (e) {
      // ignore
    }

    scannerRef.current = null;
  };

  const waitForElement = async (id) => {
    for (let i = 0; i < 10; i++) {
      const el = document.getElementById(id);
      if (el) return el;
      await new Promise((r) => setTimeout(r, 100));
    }
    return null;
  };

  useEffect(() => {
    if (!enabled) {
      stopScanner();
      return;
    }

    let isMounted = true;

    const startScanner = async () => {
      if (isStartingRef.current) return;
      isStartingRef.current = true;

      // 👇 đảm bảo stop xong trước khi start lại
      await stopScanner();

      const el = await waitForElement(QR_ID);
      if (!el || !isMounted) {
        isStartingRef.current = false;
        return;
      }

      const scanner = new Html5Qrcode(QR_ID);
      scannerRef.current = scanner;

      try {
        await scanner.start(
          { facingMode: "environment" },
          { fps: 10, qrbox: 250 },
          (decodedText) => {
            const now = Date.now();
            if (now - lastScanRef.current < 2000) return;

            lastScanRef.current = now;
            onScanRef.current?.(decodedText);
          }
        );
      } catch (err) {
        console.error("QR start error:", err);
      }

      isStartingRef.current = false;
    };

    startScanner();

    return () => {
      isMounted = false;
      stopScanner();
    };
  }, [enabled]);
};