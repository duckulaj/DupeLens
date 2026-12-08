package uk.co.dupelens.service;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import uk.co.dupelens.repository.FileRepository;
import uk.co.dupelens.repository.ScanRepository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class DuplicateScannerServiceTest {
    @Test
    void clearsIndexAndHistoryWhenNoScanIsActive() {
        FileRepository files = mock(FileRepository.class);
        ScanRepository scans = mock(ScanRepository.class);
        DuplicateScannerService scanner = scanner(files, scans, new ScanProgressService());

        assertTrue(scanner.clearIndex());

        verify(files).clearAll();
        verify(scans).clearHistory();
    }

    @Test
    void doesNotClearDatabaseDuringAnActiveScan() {
        FileRepository files = mock(FileRepository.class);
        ScanRepository scans = mock(ScanRepository.class);
        ScanProgressService progress = new ScanProgressService();
        progress.begin(1);
        DuplicateScannerService scanner = scanner(files, scans, progress);

        assertFalse(scanner.clearIndex());

        verifyNoInteractions(files, scans);
    }

    private DuplicateScannerService scanner(FileRepository files, ScanRepository scans, ScanProgressService progress) {
        return new DuplicateScannerService(
                files, scans, mock(SettingsService.class), mock(FileClassifier.class), mock(HashService.class),
                mock(PerceptualHashService.class), mock(VideoFingerprintService.class), mock(OllamaAiService.class),
                progress, new SimpleMeterRegistry());
    }
}
