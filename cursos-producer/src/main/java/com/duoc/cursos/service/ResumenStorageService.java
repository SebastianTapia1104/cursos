package com.duoc.cursos.service;

import com.duoc.cursos.entity.Inscripcion;
import com.duoc.cursos.storage.ObjectStorageService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class ResumenStorageService {

    public static final String FILE_NAME = "resumen.txt";

    private final InscripcionService inscripcionService;
    private final ObjectStorageService objectStorageService;

    public ResumenStorageService(InscripcionService inscripcionService, ObjectStorageService objectStorageService) {
        this.inscripcionService = inscripcionService;
        this.objectStorageService = objectStorageService;
    }

    public Map<String, Object> subir(Long numeroResumen) {
        inscripcionService.buscarPorNumero(numeroResumen);
        byte[] contenido = inscripcionService.leerArchivoLocal(numeroResumen);
        String folder = String.valueOf(numeroResumen);
        objectStorageService.upload(folder, FILE_NAME, contenido, "text/plain");
        return Map.of(
                "numeroResumen", numeroResumen,
                "folder", folder,
                "archivo", FILE_NAME,
                "storage", objectStorageService.storageType(),
                "mensaje", "Resumen subido correctamente"
        );
    }

    public Map<String, Object> subirArchivo(Long numeroResumen, MultipartFile file) {
        inscripcionService.buscarPorNumero(numeroResumen);
        try {
            objectStorageService.upload(String.valueOf(numeroResumen), FILE_NAME, file.getBytes(),
                    file.getContentType() != null ? file.getContentType() : "text/plain");
            return Map.of(
                    "numeroResumen", numeroResumen,
                    "storage", objectStorageService.storageType(),
                    "mensaje", "Archivo subido correctamente"
            );
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo multipart", e);
        }
    }

    public byte[] descargar(Long numeroResumen) {
        inscripcionService.buscarPorNumero(numeroResumen);
        return objectStorageService.download(String.valueOf(numeroResumen), FILE_NAME);
    }

    public Map<String, Object> modificar(Long numeroResumen, String nuevoContenido) {
        Inscripcion inscripcion = inscripcionService.buscarPorNumero(numeroResumen);
        byte[] content = nuevoContenido.getBytes(StandardCharsets.UTF_8);
        String folder = String.valueOf(numeroResumen);

        if (objectStorageService.exists(folder, FILE_NAME)) {
            objectStorageService.update(folder, FILE_NAME, content, "text/plain");
        } else {
            objectStorageService.upload(folder, FILE_NAME, content, "text/plain");
        }

        inscripcionService.regenerarArchivoLocal(numeroResumen, nuevoContenido);

        return Map.of(
                "numeroResumen", inscripcion.getNumeroResumen(),
                "storage", objectStorageService.storageType(),
                "mensaje", "Resumen modificado correctamente"
        );
    }

    public Map<String, Object> borrar(Long numeroResumen) {
        inscripcionService.buscarPorNumero(numeroResumen);
        objectStorageService.delete(String.valueOf(numeroResumen), FILE_NAME);
        return Map.of(
                "numeroResumen", numeroResumen,
                "storage", objectStorageService.storageType(),
                "mensaje", "Resumen eliminado del almacenamiento"
        );
    }
}
