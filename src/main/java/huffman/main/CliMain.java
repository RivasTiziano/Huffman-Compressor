package huffman.main;

import java.io.File;
import java.io.IOException;
import java.util.List;

import huffman.def.Compresor;
import huffman.def.Descompresor;
import huffman.def.HuffmanInfo;
import huffman.def.HuffmanTable;
import imple.Factory;

public class CliMain {

    public static void main(String[] args) {
        if (args.length != 1) {
            printUsage();
            System.exit(1);
        }

        String inputPath = args[0];
        File inputFile = new File(inputPath);

        if (!inputFile.exists() || !inputFile.isFile()) {
            System.err.println("Archivo no encontrado: " + inputPath);
            System.exit(2);
        }

        if (!inputPath.endsWith(".huf") && inputFile.length() == 0) {
            System.err.println("No se puede comprimir un archivo vacio: " + inputPath);
            System.exit(2);
        }

        try {
            if (inputPath.endsWith(".huf")) {
                String outputPath = inputPath.substring(0, inputPath.length() - 4);
                descomprimir(inputPath, outputPath);
                System.out.println("Descompresion finalizada: " + outputPath);
            } else {
                comprimir(inputPath);
                System.out.println("Compresion finalizada: " + inputPath + ".huf");
            }
        } catch (Exception e) {
            System.err.println("Error ejecutando la operacion: " + e.getMessage());
            e.printStackTrace();
            System.exit(3);
        }
    }

    private static void comprimir(String inputPath) {
        Compresor compresor = Factory.getCompresor();
        HuffmanTable[] tablaOcurrencias = compresor.contarOcurrencias(inputPath);
        List<HuffmanInfo> lista = compresor.crearListaEnlazada(tablaOcurrencias);
        HuffmanInfo root = compresor.convertirListaEnArbol(lista);
        compresor.generarCodigosHuffman(root, tablaOcurrencias);
        compresor.escribirEncabezado(inputPath, tablaOcurrencias);
        compresor.escribirContenido(inputPath, tablaOcurrencias);
    }

    private static void descomprimir(String inputPath, String outputPath) throws IOException {
        Descompresor descompresor = Factory.getDescompresor();
        HuffmanInfo arbolReconstruido = new HuffmanInfo();
        long longitudOriginal = descompresor.recomponerArbol(inputPath, arbolReconstruido);
        descompresor.descomprimirArchivo(arbolReconstruido, longitudOriginal, outputPath);
    }

    private static void printUsage() {
        System.out.println("Uso:");
        System.out.println("  java -cp app.jar huffman.main.CliMain <ruta_archivo>");
        System.out.println("Comprime si el archivo NO termina en .huf");
        System.out.println("Descomprime si el archivo termina en .huf");
    }
}
