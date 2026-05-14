import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            File xmlSoubor = new File("pocasi.xml");
            if (!xmlSoubor.exists()) {
                System.err.println("soubor nenalezen");
                return;
            }
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(xmlSoubor);
            doc.getDocumentElement().normalize();

            NodeList zaznamy = doc.getElementsByTagName("zaznam");
            System.out.println("------Výpis pocasi------");
            for (int i = 0; i < zaznamy.getLength(); i++) {
                try {
                    Element zaznam = (Element) zaznamy.item(i);
                    String datum = zaznam.getElementsByTagName("datum").item(0).getTextContent();
                    String mesto = zaznam.getElementsByTagName("mesto").item(0).getTextContent();
                    double teplota = Double.parseDouble(zaznam.getElementsByTagName("teplota").item(0).getTextContent());
                    String pocasi = zaznam.getElementsByTagName("pocasi").item(0).getTextContent();
                    int srazky =  Integer.parseInt(zaznam.getElementsByTagName("srazky_mm").item(0).getTextContent());
                    if (teplota <= -10) {
                        throw new ZapornaTeplotaException("VAROVÁNÍ: Extrémní mráz - " + mesto + ", " + datum + ", " + teplota + "C");
                    } else {
                        System.out.println(mesto + " | " + datum + " | teplota: " + teplota + "C | " + pocasi + " | srážky:" + srazky + "mm");
                    }
                } catch (ZapornaTeplotaException e) {
                    System.out.println(e.getMessage());
                }
            }


            System.out.println("------Výpis pocasi 2026------");
            for (int i = 0; i < zaznamy.getLength(); i++) {
                Element zaznam = (Element) zaznamy.item(i);
                String datum = zaznam.getElementsByTagName("datum").item(0).getTextContent();
                datum = datum.substring(0, 4);
                String mesto = zaznam.getElementsByTagName("mesto").item(0).getTextContent();
                double teplota = Double.parseDouble(zaznam.getElementsByTagName("teplota").item(0).getTextContent());
                String pocasi = zaznam.getElementsByTagName("pocasi").item(0).getTextContent();
                int srazky =  Integer.parseInt(zaznam.getElementsByTagName("srazky_mm").item(0).getTextContent());
                if (datum.equals("2026")) {
                    System.out.println(mesto + " | " + datum + " | teplota: " + teplota + "C | " + pocasi + " | srážky:" + srazky + "mm");
                }
            }

            System.out.println("------Výpis dle filtrace------");
            System.out.println("Zadejte název města");
            String zadaneMest = sc.nextLine();
            boolean nalezeno = false;
            for (int i = 0; i < zaznamy.getLength(); i++) {
                Element zaznam = (Element) zaznamy.item(i);
                String datum = zaznam.getElementsByTagName("datum").item(0).getTextContent();
                String mesto = zaznam.getElementsByTagName("mesto").item(0).getTextContent();
                double teplota = Double.parseDouble(zaznam.getElementsByTagName("teplota").item(0).getTextContent());
                String pocasi = zaznam.getElementsByTagName("pocasi").item(0).getTextContent();
                int srazky =  Integer.parseInt(zaznam.getElementsByTagName("srazky_mm").item(0).getTextContent());
                if (mesto.equalsIgnoreCase(zadaneMest)) {
                    System.out.println(mesto + " | " + datum + " | teplota: " + teplota + "C | " + pocasi + " | srážky:" + srazky + "mm");
                    nalezeno = true;
                }
            }

            if (!nalezeno) {
                System.out.println("Město: " + zadaneMest + " nebylo nalezeno.");
            }

            double prumernaTeplota = 0;
            double maximalniTeplota = -9999999;
            double minimalniTeplota = 9999999;
            int pocetZaznamuTeplot = 0;
            System.out.println("------Statistiky pocasi------");
            for (int i = 0; i < zaznamy.getLength(); i++) {
                Element zaznam = (Element) zaznamy.item(i);
                double teplota = Double.parseDouble(zaznam.getElementsByTagName("teplota").item(0).getTextContent());
                if (teplota > maximalniTeplota) {
                    maximalniTeplota = teplota;
                }
                if (teplota < minimalniTeplota) {
                    minimalniTeplota = teplota;
                }
                prumernaTeplota += teplota;
                pocetZaznamuTeplot++;
            }
            prumernaTeplota = prumernaTeplota / pocetZaznamuTeplot;
            System.out.println("Průměrná teplota: " + prumernaTeplota + "C");
            System.out.println("Maximlní teplota: " + maximalniTeplota + "C");
            System.out.println("Minim teplota: " + minimalniTeplota + "C");

            int jasno = 0;
            int oblacno = 0;
            int zatazeno = 0;
            int dest = 0;
            int snih = 0;
            System.out.println("------Přehled typů počasí------");
            for (int i = 0; i < zaznamy.getLength(); i++) {
                Element zaznam = (Element) zaznamy.item(i);
                String pocasi = zaznam.getElementsByTagName("pocasi").item(0).getTextContent();
                if (pocasi.equals("jasno")) {
                    jasno++;
                } else if (pocasi.equals("oblacno")) {
                    oblacno++;
                }  else if (pocasi.equals("zatazeno")) {
                    zatazeno++;
                }  else if (pocasi.equals("dest")) {
                    dest++;
                }   else if (pocasi.equals("snih")) {
                    snih++;
                }
            }
            System.out.println("jasno: " + jasno + "x | oblacno: " + oblacno + "x | zatazeno: " + zatazeno + "x | dest: " + dest + "x | snih: " + snih + "x");


        }
        catch (ParserConfigurationException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (SAXException e) {
            throw new RuntimeException(e);
        }
    }
}