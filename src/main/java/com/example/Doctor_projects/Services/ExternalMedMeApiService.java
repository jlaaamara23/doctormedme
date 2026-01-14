package com.example.Doctor_projects.Services;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import com.example.Doctor_projects.model.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jayway.jsonpath.JsonPath;

@Service
public class ExternalMedMeApiService {
	private final WebClient webClient;
    

    private final RestTemplate restTemplate = new RestTemplate();

 
    private static final String MEDME_URL = "https://apiv2.med.me/rpc";
    private static final String CRAC_URL  = "https://cracslots.gbooking.ru/rpc";
    private static final String API_URL   = "https://api.gbooking.ru/rpc";
    private static final String TOKEN = "e0197978f235b1fbe2ecc386af12ddf5c1594219";
    private static final String USER  = "67e16c3d5ce3f65a969705a0";
    private Map<String, String> cachedTaxonomies;
    private final ObjectMapper objectMapper;
    public ExternalMedMeApiService(WebClient webClient, ObjectMapper objectMapper) {
        this.webClient = webClient;
        this.objectMapper = objectMapper;
    }

    private String callApi(String url, Map<String, Object> body) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(body, headers);

        return restTemplate.postForObject(url, entity, String.class);
    }

  
    public String getNetworkData() {

        Map<String, Object> body = Map.of(
            "jsonrpc", "2.0",
            "id", 7,
            "cred", Map.of(
                "token", TOKEN,
                "user", USER
            ),
            "method", "business.get_network_data",
            "params", Map.of(
                "networkID", 456
            )
        );

        return callApi(MEDME_URL,body);
    }


 
    public String getBusinessProfileById(String businessId) {

        Map<String, Object> body = Map.of(
            "jsonrpc", "2.0",
            "id", 2,
            "cred", Map.of(
                "token", TOKEN,
                "user", USER
            ),
            "method", "business.get_profile_by_id",
            "params", Map.of(
                "business", Map.of(
                    "id", businessId
                ),
                "skip_worker_sorting", true
            )
        );

        return callApi(MEDME_URL, body);
    }

 
    public String getSlots(
            String businessId,
            String resourceId,
            String taxonomyId,
            String fromDate,
            String toDate
            ,int duration
    ) {

        Map<String, Object> body = Map.of(
            "jsonrpc", "2.0",
            "id", 1,
            "cred", Map.of(
                "token", TOKEN,
                "user", USER
            ),
            "method", "CracSlots.GetCRACResourcesAndRooms",
            "params", Map.of(
                "business", Map.of(
                    "id", businessId,
                    "widget_configuration", Map.of(
                        "cracServer", "CRAC_PROD3",
                        "mostFreeEnable", true
                    ),
                    "general_info", Map.of(
                        "timezone", "Europe/Moscow"
                    )
                ),
                "filters", Map.of(
                    "resources", List.of(
                        Map.of(
                            "id", resourceId,
                            "duration", duration   
                        )
                    ),
                    "taxonomies", List.of(taxonomyId),
                    "rooms", List.of(),
                    "date", Map.of(
                        "from", fromDate,
                        "to", toDate
                    )
                )
            )
        );

        return callApi(CRAC_URL, body);
    }

   
    public String getFirstAvailableSlot(
            String businessId,
            String resourceId,
            String taxonomyId,
            int duration
    ) {

        String from = Instant.now()
                .truncatedTo(ChronoUnit.DAYS)
                .toString();

        String to = Instant.now()
                .plus(7, ChronoUnit.DAYS)
                .truncatedTo(ChronoUnit.DAYS)
                .toString();

        Map<String, Object> body = Map.of(
            "jsonrpc", "2.0",
            "id", 1,
            "cred", Map.of(
                "token", TOKEN,
                "user", USER
            ),
            "method", "CracSlots.GetCRACResourcesAndRooms",
            "params", Map.of(
                "business", Map.of(
                    "id", businessId,
                    "widget_configuration", Map.of(
                        "cracServer", "CRAC_PROD3"
                    ),
                    "general_info", Map.of(
                        "timezone", "Europe/Moscow"
                    )
                ),
                "filters", Map.of(
                    "resources", List.of(
                        Map.of(
                            "id", resourceId,
                            "duration", duration   // ✅ דינמי
                        )
                    ),
                    "taxonomies", List.of(taxonomyId),
                    "rooms", List.of(),
                    "date", Map.of(
                        "from", from,
                        "to",   to
                    )
                )
            )
        );

        return callApi(CRAC_URL, body);
    }


    
    
    
    private Map<String, String> buildBusinessIdToNameMap(String networkJson) throws Exception {
        Map<String, String> map = new HashMap<>();
        JsonNode root = objectMapper.readTree(networkJson);
        JsonNode businesses = root.at("/result/networkWidgetConfiguration").get(0).get("businesses");

        for (JsonNode b : businesses) {
            String businessId = b.get("internalID").asText();
            String name = null;

            if (b.hasNonNull("name") && !b.get("name").asText().isBlank()) {
                name = b.get("name").asText();
            } else if (b.hasNonNull("title") && !b.get("title").asText().isBlank()) {
                name = b.get("title").asText();
            } else if (b.hasNonNull("label") && !b.get("label").asText().isBlank()) {
                name = b.get("label").asText();
            }

         
            if (name == null || name.isBlank()) {
                name = "General Service (" + businessId + ")"; 
            }

            map.put(businessId, name.trim());
        }
        return map;
    }


    private String extractBusinessNameFromProfile(String profileJson) throws Exception {
        JsonNode root = objectMapper.readTree(profileJson);
        
        
        JsonNode generalInfo = root.at("/result/business/general_info");
        
        if (generalInfo.hasNonNull("name")) {
            String rawName = generalInfo.get("name").asText();
            
           
            String cleanName = rawName.replaceAll("^[0-9\\s\\-]*", "").trim();
            
            return cleanName.isEmpty() ? rawName : cleanName;
        }

        return "מחלקה ללא שם"; 
    }

    public List<String> extractBusinessIds(String networkJson)
            throws Exception {

        List<String> ids = new ArrayList<>();

        JsonNode root = objectMapper.readTree(networkJson);

        JsonNode businesses =
            root.at("/result/networkWidgetConfiguration").get(0).get("businesses");

        for (JsonNode b : businesses) {
            ids.add(b.get("internalID").asText());
        }

        return ids;
    }



    public Map<String, Map<String, Map<String, Object>>> getServicesBySpecialty() throws Exception {
        Map<String, Map<String, Map<String, Object>>> result = new LinkedHashMap<>();

        String networkJson = getNetworkData();
        List<String> businessIds = extractBusinessIds(networkJson);

        for (String businessId : businessIds) {
            String profileJson = getBusinessProfileById(businessId);
            String specialty = extractBusinessNameFromProfile(profileJson);

            Map<String, Map<String, Object>> services = extractServices(profileJson);

            if (!services.isEmpty()) {
                result.computeIfAbsent(specialty, k -> new LinkedHashMap<>())
                      .putAll(services);
            }
        }
        return result;
    }


    private Map<String, Map<String, Object>> extractServices(String profileJson) throws Exception {
        Map<String, Map<String, Object>> servicesMap = new LinkedHashMap<>();
        JsonNode root = objectMapper.readTree(profileJson);
        
        JsonNode taxonomies = root.at("/result/business/taxonomies");
        JsonNode resources = root.at("/result/business/resources");

        for (JsonNode t : taxonomies) {
            if (!"SERVICE".equals(t.path("taxonomyType").asText()) || !t.path("active").asBoolean()) {
                continue;
            }

            String taxId = t.get("id").asText();
            JsonNode alias = t.path("alias");
            String name = alias.has("he-il") ? alias.get("he-il").asText() : 
                         (alias.has("en-us") ? alias.get("en-us").asText() : null);

            if (name == null || name.isBlank() || name.contains("Наращивание ногтей")) continue;

            Map<String, Object> details = new HashMap<>();
            details.put("taxonomyId", taxId);
            details.put("duration", t.path("duration").asInt(20));
            details.put("resources", new ArrayList<Map<String, String>>()); 
            
            servicesMap.put(name.trim(), details);
        }

        for (JsonNode r : resources) {
            if (!"ACTIVE".equals(r.path("status").asText())) continue;

            String resId = r.get("id").asText();
            String resName = r.has("nickname") ? r.get("nickname").asText() : r.get("name").asText();
            
            JsonNode linkedTaxonomies = r.path("taxonomies");
            if (linkedTaxonomies.isArray()) {
                for (JsonNode taxNode : linkedTaxonomies) {
                    String targetTaxId = taxNode.asText();
                    
                    for (Map<String, Object> serviceDetails : servicesMap.values()) {
                        if (serviceDetails.get("taxonomyId").equals(targetTaxId)) {
                            List<Map<String, String>> resList = (List<Map<String, String>>) serviceDetails.get("resources");
                            resList.add(Map.of("id", resId, "name", resName));
                        }
                    }
                }
            }
        }
        return servicesMap;
    }
    public String getBusinessNameById(String businessId) throws Exception {

        String networkJson = getNetworkData();
        JsonNode root = objectMapper.readTree(networkJson);

        JsonNode businesses =
            root.at("/result/networkWidgetConfiguration").get(0).get("businesses");

        for (JsonNode b : businesses) {

            String id = b.get("internalID").asText();
            if (!id.equals(businessId)) continue;

            if (b.hasNonNull("name")) {
                return b.get("name").asText().trim();
            }
            if (b.hasNonNull("title")) {
                return b.get("title").asText().trim();
            }
            if (b.hasNonNull("label")) {
                return b.get("label").asText().trim();
            }

            return "UNKNOWN_SPECIALTY";
        }

        throw new RuntimeException("Business ID not found: " + businessId);
    }
    public List<String> extractFromMap(String aiMessage) throws Exception {

        Map<String, Map<String, Map<String, Object>>> result = getServicesBySpecialty();

        Map<String, String> businessIds = Map.of(
            "קרדיולוגיה", "4000000008541",
            "גסטרואנטרולוגיה", "4000000008542",
            "נוירולוגיה", "4000000008543",
            "CT", "4000000008544"
        );

        Map<String, Map<String, Object>> services = result.get(aiMessage);

        if (services == null) {
            throw new Exception("Specialty not found: " + aiMessage);
        }

        String businessId = businessIds.get(aiMessage);

        if (businessId == null) {
            throw new Exception("Business ID not found for specialty: " + aiMessage);
        }

        for (Map<String, Object> serviceData : services.values()) {

            String taxonomy = (String) serviceData.get("taxonomyId");
            Integer duration = (Integer) serviceData.get("duration");

            List<Map<String, String>> resources =
                    (List<Map<String, String>>) serviceData.get("resources");
            List<String> res = new ArrayList<>();

            if (resources != null && !resources.isEmpty()) {

                for (Map<String, String> r : resources) {
                    String resourceId = r.get("id");
                    if (resourceId != null && !resourceId.isBlank()) {
                        res.add(resourceId);
                    }
                }

                return List.of(
                    businessId,
                    taxonomy,
                    res.toString(),
                    duration.toString()
                    
                );
            }
        }

        throw new Exception("No resources found for specialty: " + aiMessage);
    }
    public static String callCrac(
            String businessId,
            String taxonomyId,
            String resourceId,
            int duration,
            String fromDate,
            String toDate
    ) {

        String jsonBody =
            "{"
          + "\"jsonrpc\":\"2.0\","
          + "\"id\":1,"
          + "\"cred\":{},"
          + "\"method\":\"CracSlots.GetCRACResourcesAndRooms\","
          + "\"params\":{"
              + "\"business\":{"
                  + "\"id\":\"" + businessId + "\","
                  + "\"widget_configuration\":{"
                      + "\"cracServer\":\"CRAC_PROD3\","
                      + "\"mostFreeEnable\":true"
                  + "},"
                  + "\"general_info\":{"
                      + "\"timezone\":\"Europe/Moscow\""
                  + "}"
              + "},"
              + "\"filters\":{"
                  + "\"resources\":["
                      + "{"
                          + "\"id\":\"" + resourceId + "\","
                          + "\"duration\":" + duration
                      + "}"
                  + "],"
                  + "\"taxonomies\":[\"" + taxonomyId + "\"],"
                  + "\"rooms\":[],"
                  + "\"date\":{"
                      + "\"from\":\"" + fromDate + "\","
                      + "\"to\":\"" + toDate + "\""
                  + "}"
              + "}"
          + "}"
        + "}";

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(jsonBody, headers);

        return restTemplate
                .postForObject("https://cracslots.gbooking.ru/rpc", request, String.class);
    }
    
    public SlotsContextResponse getSlotsContextFromAi(String aiMessage)
            throws Exception {

        List<String> data = extractFromMap(aiMessage);

        String businessId = data.get(0);
        String taxonomyId = data.get(1);
        String resourceId = data.get(2)
                .replace("[", "")
                .replace("]", "")
                .split(",")[0]
                .trim();
        int duration = Integer.parseInt(data.get(3));

        String fromDate = Instant.now()
                .truncatedTo(ChronoUnit.DAYS)
                .toString();

        String toDate = Instant.now()
                .truncatedTo(ChronoUnit.DAYS)
                .plus(6, ChronoUnit.DAYS)
                .toString();

        String cracJson = callCrac(
                businessId,
                taxonomyId,
                resourceId,
                duration,
                fromDate,
                toDate
        );
        System.out.println("CRAC RAW RESPONSE:\n" + cracJson);

        List<FreeDay> freeDays = extractFreeDays(cracJson);

        if (freeDays == null || freeDays.isEmpty()) {
            throw new Exception("No available appointments found");
        }

        boolean hasSlots = freeDays.stream()
                .anyMatch(d -> d.getFreeSlots() != null && !d.getFreeSlots().isEmpty());

        if (!hasSlots) {
            throw new Exception("No available appointments found");
        }

        return new SlotsContextResponse(
                businessId,
                taxonomyId,
                resourceId,
                duration,
                freeDays
        );
    }




    public static String callCracFreeByDate(
            String businessId,
            String taxonomyId,
            List<String> resourceIds,
            int duration,
            String location
    ) {

        String resourcesJson = resourceIds.stream()
                .map(id -> "\"" + id.trim() + "\"")
                .collect(Collectors.joining(","));

        String jsonBody =
            "{"
          + "\"jsonrpc\":\"2.0\","
          + "\"id\":1,"
          + "\"cred\":{},"
          + "\"method\":\"Crac.CRACResourcesFreeByDateV2\","
          + "\"params\":[{"
              + "\"business\":{"
                  + "\"id\":\"" + businessId + "\""
              + "},"
              + "\"taxonomy\":{"
                  + "\"id\":\"" + taxonomyId + "\""
              + "},"
              + "\"resources\":[" + resourcesJson + "],"
              + "\"duration\":" + duration + ","
              + "\"location\":\"" + location + "\""
          + "}]"
          + "}";

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(jsonBody, headers);

        return restTemplate.postForObject(
                "https://crac-prod3.gbooking.ru/rpc",
                request,
                String.class
        );
    }
    public String getFreeResourcesByDate(String aiMessage) throws Exception {

        List<String> data = extractFromMap(aiMessage);

        String businessId = data.get(0);
        String taxonomyId = data.get(1);
        int duration = Integer.parseInt(data.get(3));

       
        String resourcesStr = data.get(2)
                .replace("[", "")
                .replace("]", "");

        List<String> resourceIds = Arrays.stream(resourcesStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        return callCracFreeByDate(
                businessId,
                taxonomyId,
                resourceIds,
                duration,
                "Europe/Moscow"
        );
    }
    public String getSlotsForToday(
            String businessId,
            String taxonomyId,
            String resourceId,
            int duration
    ) {

        String today = LocalDate.now(ZoneOffset.UTC)
                .atStartOfDay()
                .toString();

        String tomorrow = LocalDate.now(ZoneOffset.UTC)
                .plusDays(1)
                .atStartOfDay()
                .toString();

        String json =
            "{"
          + "\"jsonrpc\":\"2.0\","
          + "\"id\":1,"
          + "\"cred\":{},"
          + "\"method\":\"CracSlots.GetCRACResourcesAndRooms\","
          + "\"params\":{"
              + "\"business\":{"
                  + "\"id\":\"" + businessId + "\","
                  + "\"widget_configuration\":{"
                      + "\"cracServer\":\"CRAC_PROD\","
                      + "\"mostFreeEnable\":true"
                  + "},"
                  + "\"general_info\":{"
                      + "\"timezone\":\"Europe/Moscow\""
                  + "}"
              + "},"
              + "\"filters\":{"
                  + "\"resources\":[{"
                      + "\"id\":\"" + resourceId + "\","
                      + "\"duration\":" + duration
                  + "}],"
                  + "\"taxonomies\":[\"" + taxonomyId + "\"],"
                  + "\"rooms\":[],"
                  + "\"date\":{"
                      + "\"from\":\"" + today + "\","
                      + "\"to\":\"" + tomorrow + "\""
                  + "}"
              + "}"
          + "}"
        + "}";

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(json, headers);

        return restTemplate.postForObject(
        		"https://api.gbooking.ru/rpc",
                request,
                String.class
        );
    }

    public List<TimeSlot> parseSlots(String json) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);

        List<TimeSlot> slots = new ArrayList<>();

        for (JsonNode day : root.path("result").path("slots")) {
            for (JsonNode res : day.path("resources")) {

                String resourceId = res.get("resourceId").asText();

                for (JsonNode cut : res.path("cutSlots")) {
                    if (cut.get("available").asBoolean()) {
                        TimeSlot s = new TimeSlot();
                        s.resourceId = resourceId;
                        s.start = cut.get("start").asInt();
                        s.end = cut.get("end").asInt();
                        slots.add(s);
                    }
                }
            }
        }

        return slots;
    }
    public String toIsoDateTime(int minutesFromMidnight) {

        LocalDate today = LocalDate.now();
        LocalTime time = LocalTime.of(minutesFromMidnight / 60, minutesFromMidnight % 60);

        return LocalDateTime.of(today, time).toString();
    }
    private String slotToIso(int minutesFromMidnight, String date) {
        return ZonedDateTime.of(
                LocalDate.parse(date),                        
                LocalTime.of(minutesFromMidnight / 60,
                             minutesFromMidnight % 60),
                ZoneOffset.UTC                                 
        ).toInstant().toString();                             
    }
    public String ensureClient(String businessId, ReserveAppointmentRequest req) {
        
        String name = (req.patientName != null && !req.patientName.isEmpty()) 
            ? req.patientName : "Guest";
        String surname = (req.patientSurname != null && !req.patientSurname.isEmpty()) 
            ? req.patientSurname : "User";
        String phone = (req.patientPhone != null && !req.patientPhone.isEmpty()) 
            ? req.patientPhone : "0500000000";
        String email = (req.patientEmail != null && !req.patientEmail.isEmpty()) 
            ? req.patientEmail : "patient@example.com";
        
        
        String countryCode = "972";
        String areaCode = "";
        String number = "";
        
        if (phone.startsWith("972")) {
           
            countryCode = "972";
            areaCode = phone.substring(3, 5); 
            number = phone.substring(5);       
        } else if (phone.startsWith("0")) {
            
            countryCode = "972";
            areaCode = phone.substring(1, 3);  
            number = phone.substring(3);       
        } else {
            
            countryCode = "972";
            areaCode = phone.length() >= 2 ? phone.substring(0, 2) : "50";
            number = phone.length() > 2 ? phone.substring(2) : phone;
        }

        String json = "{"
            + "\"jsonrpc\":\"2.0\","
            + "\"id\":18,"
            + "\"cred\":{"
                + "\"token\":\"" + TOKEN + "\","
                + "\"user\":\"" + USER + "\""
            + "},"
            + "\"method\":\"client.add_client\","
            + "\"params\":{"
                + "\"business\":{"
                    + "\"id\":\"" + businessId + "\""
                + "},"
                + "\"client\":{"
                    + "\"name\":\"" + name + "\","
                    + "\"surname\":\"" + surname + "\","
                    + "\"phone\":[{"
                        + "\"country_code\":\"" + countryCode + "\","
                        + "\"area_code\":\"" + areaCode + "\","
                        + "\"number\":\"" + number + "\""
                    + "}],"
                    + "\"email\":[\"" + email + "\"]"
                + "}"
            + "}"
            + "}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String response = restTemplate.postForObject(
            "https://api.gbooking.ru/rpc",
            new HttpEntity<>(json, headers),
            String.class
        );

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);
            
           
            if (root.has("error")) {
                throw new RuntimeException("API Error: " + root.path("error").asText());
            }
            
            return root.path("result").path("client").path("id").asText();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get client ID: " + e.getMessage(), e);
        }
    }

    public String reserveAppointment(
            String businessId,
            String taxonomyId,
            String resourceId,
            int duration,
            String startFromCrac,
            ReserveAppointmentRequest req  
    ) {
        
        String clientId = ensureClient(businessId, req);

        String json =
            "{"
          + "\"jsonrpc\":\"2.0\","
          + "\"id\":19,"
          + "\"cred\":{"
              + "\"token\":\"" + TOKEN + "\","
              + "\"user\":\"" + USER + "\""
          + "},"
          + "\"method\":\"appointment.reserve_appointment\","
          + "\"params\":{"
              + "\"appointment\":{"
                  + "\"start\":\"" + startFromCrac + "\","
                  + "\"duration\":" + duration + ","
                  + "\"price\":{"
                      + "\"amount\":0,"
                      + "\"currency\":\"ILS\""
                  + "}"
              + "},"
              + "\"source\":\"AI\","
              + "\"business\":{"
                  + "\"id\":\"" + businessId + "\""
              + "},"
              + "\"taxonomy\":{"
                  + "\"id\":\"" + taxonomyId + "\""
              + "},"
              + "\"client_appear\":\"NONE\","
              + "\"client\":{"
                  + "\"id\":\"" + clientId + "\""
              + "},"
              + "\"resource\":{"
                  + "\"id\":\"" + resourceId + "\""
              + "}"
          + "}"
        + "}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        
        return restTemplate.postForObject(
            "https://apiv2.med.me/rpc",  
            new HttpEntity<>(json, headers),
            String.class
        );
    }




public String reserveAppointment(
        String businessId,
        String taxonomyId,
        String resourceId,
        int duration,
        String startFromCrac
) {
    
    ReserveAppointmentRequest defaultReq = new ReserveAppointmentRequest();
    return reserveAppointment(businessId, taxonomyId, resourceId, duration, startFromCrac, defaultReq);
}



    public String chooseFreeDoctor(String cracFreeResponse, int requiredDuration)
            throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(cracFreeResponse);

        JsonNode freeArray = root.path("result").path("Free");

        String chosenDoctor = null;
        String earliestDate = null;

        for (JsonNode free : freeArray) {

            int maxFree = free.get("maxFreeMinutes").asInt();

            if (maxFree < requiredDuration) {
                continue;
            }

            String doctorId = free.get("resource").asText();
            String date = free.get("date").asText();

            if (earliestDate == null || date.compareTo(earliestDate) < 0) {
                earliestDate = date;
                chosenDoctor = doctorId;
            }
        }

        if (chosenDoctor == null) {
            throw new Exception("No doctor with enough free time found");
        }

        return chosenDoctor;
    }
    private List<String> getAllFreeDoctors(String json, int duration) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        JsonNode freeArr = mapper.readTree(json).path("result").path("Free");

        List<String> doctors = new ArrayList<>();

        for (JsonNode n : freeArr) {
            if (n.get("maxFreeMinutes").asInt() >= duration) {
                doctors.add(n.get("resource").asText());
            }
        }

        return doctors;
    }

    public AppointmentSuggestion suggestAppointment(String specialty) throws Exception {

        List<String> data = extractFromMap(specialty);

        String businessId = data.get(0);
        String taxonomyId = data.get(1);
        int duration = Integer.parseInt(data.get(3));

        String freeDoctorsJson = getFreeResourcesByDate(specialty);

        
        String chosenDoctor = chooseFreeDoctor(freeDoctorsJson, duration);

        
        String fromDate = Instant.now()
                .truncatedTo(ChronoUnit.DAYS)
                .toString();

        String toDate = Instant.now()
                .truncatedTo(ChronoUnit.DAYS)
                .plus(7, ChronoUnit.DAYS)
                .toString();

        
        String slotsJson = getSlots(
                businessId,
                chosenDoctor,
                taxonomyId,
                fromDate,
                toDate,
                duration
        );

        
        List<FreeDay> freeDays = extractFreeDays(slotsJson);

        if (freeDays.isEmpty()) {
        	return new AppointmentSuggestion(
        		    specialty,
        		    List.of() 
        		);


        }

        
        List<SuggestedSlot> suggestions = new ArrayList<>();

        for (FreeDay day : freeDays) {
            for (FreeSlot slot : day.getFreeSlots()) {

                suggestions.add(new SuggestedSlot(
                        chosenDoctor,
                        day.getDate(),
                        slot.getStart(),
                        duration
                ));

                if (suggestions.size() == 5) break;
            }
            if (suggestions.size() == 5) break;
        }

        return new AppointmentSuggestion(specialty, suggestions);
    }


    private String minutesToTime(int minutes) {
        int h = minutes / 60;
        int m = minutes % 60;
        return String.format("%02d:%02d", h, m);
    }/*
    public List<FreeDay> extractFreeDays(String rawJson) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(rawJson);

        List<FreeDay> freeDays = new ArrayList<>();

        JsonNode slots = root
                .path("result")
                .path("slots");

        for (JsonNode day : slots) {

            String date = day.get("date").asText().substring(0, 10);
            List<FreeSlot> freeSlots = new ArrayList<>();

            for (JsonNode resource : day.path("resources")) {
                for (JsonNode slot : resource.path("cutSlots")) {

                    if (slot.get("available").asBoolean()) {
                        freeSlots.add(
                            new FreeSlot(
                                minutesToTime(slot.get("start").asInt()),
                                minutesToTime(slot.get("end").asInt())
                            )
                        );
                    }
                }
            }

            if (!freeSlots.isEmpty()) {
                freeDays.add(new FreeDay(date, freeSlots));
            }
        }

        return freeDays;
    }
    */
    public String reserveFromSuggestion(SuggestedSlot slot, String specialty) throws Exception {

        List<String> data = extractFromMap(specialty);

        String businessId = data.get(0);
        String taxonomyId = data.get(1);

        String startIso = ZonedDateTime.of(
                LocalDate.parse(slot.getDate()),
                LocalTime.parse(slot.getTime()),
                ZoneOffset.UTC
        ).toInstant().toString();

        return reserveAppointment(
                businessId,
                taxonomyId,
                slot.getDoctor(),
                slot.getDuration(),
                startIso
        );
    }
    public String addClient(
            String businessId,
            String firstName,
            String lastName,
            String countryCode,
            String areaCode,
            String phoneNumber,
            String email
    ) throws Exception {

        Map<String, Object> body = Map.of(
            "jsonrpc", "2.0",
            "id", 18,
            "cred", Map.of(
                "token", TOKEN,
                "user", USER
            ),
            "method", "client.add_client",
            "params", Map.of(
                "business", Map.of(
                    "id", businessId
                ),
                "client", Map.of(
                    "name", firstName,
                    "surname", lastName,
                    "phone", List.of(
                        Map.of(
                            "country_code", countryCode,
                            "area_code", areaCode,
                            "number", phoneNumber
                        )
                    ),
                    "email", List.of(email)
                )
            )
        );

        String responseJson = callApi(MEDME_URL, body);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(responseJson);

        JsonNode clientNode = root.path("result").path("client");
        if (clientNode.isMissingNode()) {
            throw new RuntimeException("Client creation failed");
        }

        return clientNode.path("id").asText();
    }
    public String confirmAppointment(String appointmentId, String clientId) {

        String json =
            "{"
          + "\"jsonrpc\":\"2.0\","
          + "\"id\":19,"
          + "\"cred\":{"
              + "\"token\":\"" + TOKEN + "\","
              + "\"user\":\"" + USER + "\""
          + "},"
          + "\"method\":\"appointment.client_confirm_appointment\","
          + "\"params\":{"
              + "\"appointment\":{"
                  + "\"id\":\"" + appointmentId + "\""
              + "},"
              + "\"client\":{"
                  + "\"id\":\"" + clientId + "\""
              + "}"
          + "}"
          + "}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        return restTemplate.postForObject(
            "https://api.gbooking.ru/rpc",
            new HttpEntity<>(json, headers),
            String.class
        );
    }
    public SlotsContextResponse getSlotsForService(
            String businessId,
            String taxonomyId,
            String resourceId,
            int duration
    ) throws Exception {

        
    	if (resourceId == null || resourceId.isBlank()) {
    	    
    	    throw new RuntimeException(
    	        "ResourceId is required for business " + businessId
    	    );
    	}
if (resourceId == null || resourceId.isBlank()) {
            resourceId = getFirstAvailableResource(businessId);
        }

        String fromDate = Instant.now()
                .truncatedTo(ChronoUnit.DAYS)
                .toString();

        String toDate = Instant.now()
                .plus(6, ChronoUnit.DAYS)
                .truncatedTo(ChronoUnit.DAYS)
                .toString();

        String cracJson = callCrac(
                businessId,
                taxonomyId,
                resourceId,
                duration,
                fromDate,
                toDate
        );

        List<FreeDay> freeDays = extractFreeDays(cracJson);

        return new SlotsContextResponse(
                businessId,
                taxonomyId,
                resourceId,
                duration,
                freeDays
        );
    }
    public String getFirstAvailableResource(String businessId) throws Exception {

        String profileJson = getBusinessProfileById(businessId);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(profileJson);

        JsonNode workers = root.path("result").path("business").path("workers");

        if (!workers.isArray() || workers.isEmpty()) {
            throw new RuntimeException(
                "No available resources (doctors) for business " + businessId
            );
        }

        return workers.get(0).path("id").asText();
    }


    public List<ServiceOption> getServiceOptionsForSpecialty(String specialty) throws Exception {

        if (specialty == null || specialty.isBlank()) {
            throw new RuntimeException("Specialty is missing");
        }

        Map<String, String> businessMap = new HashMap<>();
        businessMap.put("קרדיולוגיה", "4000000008541");
        businessMap.put("גסטרואנטרולוגיה", "4000000008542"); 
        businessMap.put("נוירולוגיה", "4000000008543");
        businessMap.put("CT", "4000000008544");
        businessMap.put("אורתופדיה", "4000000008545"); 

        String businessId = businessMap.get(specialty.trim());

        if (businessId == null) {
            throw new RuntimeException("No business mapped for specialty: " + specialty);
        }

        String profileJson = getBusinessProfileById(businessId);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(profileJson);
        JsonNode taxonomies = root.at("/result/business/taxonomies");

        if (!taxonomies.isArray()) {
            throw new RuntimeException("Taxonomies not found or invalid");
        }

        List<ServiceOption> services = new ArrayList<>();

        for (JsonNode t : taxonomies) {

            if (!"SERVICE".equalsIgnoreCase(t.path("taxonomyType").asText())) continue;
            if (!t.path("active").asBoolean(false)) continue;

            String taxonomyId = t.path("id").asText(null);
            if (taxonomyId == null) continue;

            int duration = t.path("duration").asInt(15);

            String name = null;

            if (t.has("alias")) {
                JsonNode alias = t.get("alias");
                if (alias.has("he-il")) {
                    name = alias.get("he-il").asText();
                } else if (alias.has("en-us")) {
                    name = alias.get("en-us").asText();
                }
            }

            if (name == null || name.isBlank()) {
                name = "Service " + taxonomyId;
            }

            services.add(new ServiceOption(taxonomyId, name, duration));
        }

        return services;
    }
    

      

        private final RestTemplate rest = new RestTemplate();
        private final ObjectMapper mapper = new ObjectMapper();

        /* -------------------------------------------------- */
        /* 🔹 BASIC CALL */
        private String call(String url, Object body) {
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            return rest.postForObject(url, new HttpEntity<>(body, h), String.class);
        }

        /* -------------------------------------------------- */
        /* 🔹 BUSINESS BY SPECIALTY */
        public String businessIdBySpecialty(String specialty) {
            return Map.of(
                    "קרדיולוגיה", "4000000008541",
                    "גסטרואנטרולוגיה", "4000000008542",
                    "נוירולוגיה", "4000000008543"
            ).get(specialty);
        }

        /* -------------------------------------------------- */
        /* 🔹 SERVICES (TAXONOMIES) */
        public List<ServiceOption> getServices(String specialty) throws Exception {

            String businessId = businessIdBySpecialty(specialty);
            if (businessId == null)
                throw new RuntimeException("No business for " + specialty);

            String profile = getBusinessProfile(businessId);
            JsonNode taxonomies = mapper.readTree(profile)
                    .at("/result/business/taxonomies");

            List<ServiceOption> list = new ArrayList<>();

            for (JsonNode t : taxonomies) {
                if (!t.path("active").asBoolean()) continue;
                if (!"SERVICE".equals(t.path("taxonomyType").asText())) continue;

                String id = t.path("id").asText();
                int duration = t.path("duration").asInt(15);

                String name = t.path("alias").path("he-il").asText(
                        t.path("alias").path("en-us").asText("Service")
                );

                list.add(new ServiceOption(id, name, duration));
            }
            return list;
        }

        /* -------------------------------------------------- */
        /* 🔹 RESOURCES */
        public List<ResourceDto> getResources(
                String businessId,
                String taxonomyId
        ) throws Exception {

            String profile = getBusinessProfile(businessId);
            JsonNode resources = mapper.readTree(profile)
                    .at("/result/business/resources");

            List<ResourceDto> list = new ArrayList<>();

            for (JsonNode r : resources) {
                if (!"ACTIVE".equals(r.path("status").asText())) continue;

                if (r.path("taxonomies").isArray()) {
                    for (JsonNode t : r.path("taxonomies")) {
                        if (t.asText().equals(taxonomyId)) {
                            list.add(new ResourceDto(
                                    r.get("id").asText(),
                                    r.path("nickname")
                                     .asText(r.path("name").asText())
                            ));
                            break;
                        }
                    }
                }
            }
            return list;
        }

        /* -------------------------------------------------- */
        /* 🔹 SLOTS */
        public SlotsContextResponse getSlots(
                String businessId,
                String taxonomyId,
                String resourceId,
                int duration
        ) throws Exception {

            String from = Instant.now().truncatedTo(ChronoUnit.DAYS).toString();
            String to = Instant.now()
            	    .plus(14, ChronoUnit.DAYS)
            	    .truncatedTo(ChronoUnit.DAYS)
            	    .toString();


            String json = call(API_URL, Map.of(
                    "jsonrpc","2.0",
                    "id",1,
                    "method","CracSlots.GetCRACResourcesAndRooms",
                    "params",Map.of(
                            "business",Map.of(
                                    "id",businessId,
                                    "general_info",Map.of("timezone","Europe/Moscow"),
                                    "widget_configuration",Map.of("cracServer","CRAC_PROD3")
                            ),
                            "filters",Map.of(
                                    "resources",List.of(
                                            Map.of("id",resourceId,"duration",duration)
                                    ),
                                    "taxonomies",List.of(taxonomyId),
                                    "rooms",List.of(),
                                    "date",Map.of("from",from,"to",to)
                            )
                    )
            ));

            List<FreeDay> days = extractFreeDays(json);

            return new SlotsContextResponse(
                    businessId, taxonomyId, resourceId, duration, days
            );
        }

        /* -------------------------------------------------- */
        /* 🔹 RESERVE */
        public String reserve(
                String businessId,
                String taxonomyId,
                String resourceId,
                int duration,
                String isoStart
        ) {

            String json = call(CRAC_URL, Map.of(
                    "jsonrpc","2.0",
                    "id",19,
                    "cred",Map.of("token",TOKEN,"user",USER),
                    "method","appointment.reserve_appointment",
                    "params",Map.of(
                            "appointment",Map.of(
                                    "start",isoStart,
                                    "duration",duration,
                                    "price",Map.of("amount",0,"currency","ILS")
                            ),
                            "business",Map.of("id",businessId),
                            "taxonomy",Map.of("id",taxonomyId),
                            "resource",Map.of("id",resourceId)
                    )
            ));
            return json;
        }

        /* -------------------------------------------------- */
        private String getBusinessProfile(String businessId) {
            return call(MEDME_URL, Map.of(
                    "jsonrpc","2.0",
                    "id",2,
                    "cred",Map.of("token",TOKEN,"user",USER),
                    "method","business.get_profile_by_id",
                    "params",Map.of("business",Map.of("id",businessId))
            ));
        }

        private List<FreeDay> extractFreeDays(String json) throws Exception {
            List<FreeDay> days = new ArrayList<>();
            JsonNode slots = mapper.readTree(json).path("result").path("slots");

            for (JsonNode d : slots) {
                String date = d.get("date").asText().substring(0,10);
                List<FreeSlot> list = new ArrayList<>();

                for (JsonNode r : d.path("resources")) {
                    for (JsonNode c : r.path("cutSlots")) {
                        if (c.path("available").asBoolean()) {
                            list.add(new FreeSlot(
                                    minutes(c.get("start").asInt()),
                                    minutes(c.get("end").asInt())
                            ));
                        }
                    }
                }
                if (!list.isEmpty()) days.add(new FreeDay(date,list));
            }
            return days;
        }

        private String minutes(int m) {
            return String.format("%02d:%02d", m/60, m%60);
        }
    
        public SlotsByServiceResponse getSlotsByService(
                String businessId,
                String taxonomyId,
                int duration
        ) throws Exception {

            // 1. קבלת כל הרופאים שעובדים עם ה-taxonomy
            List<ResourceDto> doctors =
                    getResources(businessId, taxonomyId);

            if (doctors.isEmpty()) {
                return new SlotsByServiceResponse(
                        businessId, taxonomyId, duration, List.of()
                );
            }

            String from = Instant.now()
                    .truncatedTo(ChronoUnit.DAYS)
                    .toString();

            String to = Instant.now()
                    .plus(14, ChronoUnit.DAYS)
                    .truncatedTo(ChronoUnit.DAYS)
                    .toString();

            List<SlotWithDoctor> result = new ArrayList<>();

            // 2. CRAC לכל רופא
            for (ResourceDto doctor : doctors) {

                String cracJson = callCrac(
                        businessId,
                        taxonomyId,
                        doctor.id(),
                        duration,
                        from,
                        to
                );

                List<FreeDay> freeDays = extractFreeDays(cracJson);

                for (FreeDay day : freeDays) {
                    for (FreeSlot slot : day.getFreeSlots()) {

                        result.add(new SlotWithDoctor(
                                doctor.id(),
                                doctor.name(),
                                day.getDate(),
                                slot.getStart(),
                                slot.getEnd()
                        ));
                    }
                }
            }

            return new SlotsByServiceResponse(
                    businessId,
                    taxonomyId,
                    duration,
                    result
            );
        }





    
}
