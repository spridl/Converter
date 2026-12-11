package ru.netology;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.opencsv.CSVReader;
import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.exceptions.CsvValidationException;
import org.json.simple.JSONObject;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;


import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

//import static com.sun.org.apache.bcel.internal.generic.Type.getType;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main() {
        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};
        String fileName = "data.csv";

        List<Employee> list = parseCSV(columnMapping, fileName);
        Gson gson = listToJSON(list);
        Type listType = new TypeToken<List<Employee>>() {}.getType();
        String jsonString = gson.toJson(list, listType);

        List<Employee> listXML = parseXML("data.xml");
        Gson gsonXML = listToJSON(listXML);
        Type listTypeXML = new TypeToken<List<Employee>>() {}.getType();
        String jsonStringXML = gsonXML.toJson(listXML, listTypeXML);

        jsonToFile(jsonStringXML);

//        jsonToFile(jsonString);


    }

    static List<Employee> parseCSV(String[] columnMapping, String fileName) {
        try (CSVReader csvReader = new CSVReader(new FileReader(fileName))) {
            ColumnPositionMappingStrategy<Employee> strategy =
                    new ColumnPositionMappingStrategy<>();
            strategy.setType(Employee.class);
            strategy.setColumnMapping(columnMapping);
            CsvToBean<Employee> csv = new CsvToBeanBuilder<Employee>(csvReader)
                    .withMappingStrategy(strategy)
                    .build();
            List<Employee> staff = csv.parse();
            return staff;
        } catch (IOException e) {
            e.printStackTrace();
            return  null;
        }
    }

    static Gson listToJSON(List<Employee> list) {
        GsonBuilder builder = new GsonBuilder();
        Gson gson = builder.create();
        return gson;
    }

    static void jsonToFile(String json) {
        try (FileWriter file = new
                FileWriter("new_data1.json")) {
            file.write(json);
            file.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static List<Employee> parseXML(String fileName) {
        List<Employee> staff = new ArrayList<>();

        try {
            // 1. Создаем фабрику и строитель документов
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            // 2. Парсим файл и получаем объект Document
            Document doc = (Document) builder.parse(new File(fileName));

            // 3. Получаем корневой узел (например, <staff>)
            Node root = doc.getDocumentElement();

            // 4. Извлекаем список всех дочерних узлов
            NodeList nodeList = root.getChildNodes();

            // 5. Проходим по списку узлов в цикле
            for (int i = 0; i < nodeList.getLength(); i++) {
                Node node = nodeList.item(i);

                // Важно: проверяем, что узел является именно элементом (тегом), 
                // а не переносом строки или пробелом
                if (Node.ELEMENT_NODE == node.getNodeType()) {
                    Element element = (Element) node;

                    // Извлекаем текстовые значения из вложенных тегов
                    long id = Long.parseLong(getTagValue("id", element));
                    String firstName = getTagValue("firstName", element);
                    String lastName = getTagValue("lastName", element);
                    String country = getTagValue("country", element);
                    int age = Integer.parseInt(getTagValue("age", element));

                    // Создаем объект Employee и добавляем в список
                    Employee employee = new Employee(id, firstName, lastName, country, age);
                    staff.add(employee);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return staff;
    }

    // Вспомогательный метод для удобного чтения текста внутри тега
    private static String getTagValue(String tag, Element element) {
        NodeList nodeList = element.getElementsByTagName(tag).item(0).getChildNodes();
        Node node = nodeList.item(0);
        return node.getNodeValue();
    }
}
