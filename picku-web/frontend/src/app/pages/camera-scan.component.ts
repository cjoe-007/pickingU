import { AfterViewInit, Component, ElementRef, EventEmitter, OnDestroy, Output, ViewChild } from '@angular/core';
import { BrowserMultiFormatReader, IScannerControls } from '@zxing/browser';

/**
 * Escaneo por cámara con ZXing (funciona en iPhone/Safari y Android/Chrome).
 * Requiere contexto seguro: localhost o HTTPS. Si no hay cámara/permiso,
 * avisa y el usuario puede teclear/escanear el código en el campo.
 */
@Component({
  selector: 'app-camera-scan',
  standalone: true,
  imports: [],
  template: `
    <video #video autoplay playsinline muted
           style="width:100%; max-width:360px; border-radius:8px; background:#000"></video>
    @if (mensaje) { <p class="muted">{{ mensaje }}</p> }
  `,
})
export class CameraScanComponent implements AfterViewInit, OnDestroy {
  @ViewChild('video') video!: ElementRef<HTMLVideoElement>;
  @Output() code = new EventEmitter<string>();

  mensaje = '';
  private reader = new BrowserMultiFormatReader();
  private controls?: IScannerControls;
  private done = false;

  async ngAfterViewInit(): Promise<void> {
    if (!navigator.mediaDevices?.getUserMedia) {
      this.mensaje = 'Cámara no disponible (requiere HTTPS o localhost). Usa el campo de código.';
      return;
    }
    try {
      this.controls = await this.reader.decodeFromConstraints(
        { video: { facingMode: 'environment' } },
        this.video.nativeElement,
        (result, _err, controls) => {
          if (result && !this.done) {
            this.done = true;
            controls.stop();
            this.code.emit(result.getText());
          }
        },
      );
    } catch (e) {
      this.mensaje = 'No se pudo abrir la cámara (da permiso o usa HTTPS). Usa el campo de código.';
    }
  }

  ngOnDestroy(): void {
    this.controls?.stop();
  }
}
