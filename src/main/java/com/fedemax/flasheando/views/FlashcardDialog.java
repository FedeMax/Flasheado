package com.fedemax.flasheando.views;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fedemax.flasheando.entity.Flashcard;
import com.fedemax.flasheando.entity.Mazo;
import com.fedemax.flasheando.repository.FlashcardRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class FlashcardDialog extends Dialog {

    private final TextField searchField = new TextField("Buscador Avanzado (ES -> Kanji/Kana/Romaji)");
    private final Button searchBtn = new Button("Buscar", VaadinIcon.SEARCH.create());
    
    private final TextArea frente = new TextArea("Pregunta (Kanji / Hiragana / Katakana)");
    private final TextArea reverso = new TextArea("Respuesta (Romaji / Español)");
    
    private final Binder<Flashcard> binder = new Binder<>(Flashcard.class);
    
    private final FlashcardRepository flashcardRepository;
    private final Mazo mazoActual;
    private final Runnable onSaveCallback;

    public FlashcardDialog(FlashcardRepository flashcardRepository, Mazo mazoActual, Runnable onSaveCallback) {
        this.flashcardRepository = flashcardRepository;
        this.mazoActual = mazoActual;
        this.onSaveCallback = onSaveCallback;

        setHeaderTitle("Añadir nueva Flashcard");
        setWidth("600px");
        
        searchField.setPlaceholder("Ej: perro, gato, comer");
        searchField.setWidthFull();
        searchBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        searchBtn.addClickListener(e -> translateAndSearch(searchField.getValue().trim()));
        
        HorizontalLayout searchLayout = new HorizontalLayout(searchField, searchBtn);
        searchLayout.setWidthFull();
        searchLayout.setAlignItems(VerticalLayout.Alignment.BASELINE);
        
        FormLayout formLayout = new FormLayout();
        
        frente.setRequiredIndicatorVisible(true);
        reverso.setRequiredIndicatorVisible(true);
        
        frente.setHeight("120px");
        reverso.setHeight("120px");
        
        frente.getStyle().set("color", "black");
        reverso.getStyle().set("color", "black");
        
        formLayout.add(searchLayout, frente, reverso);
        
        binder.forField(frente).asRequired("Debes ingresar una pregunta").bind(Flashcard::getFrente, Flashcard::setFrente);
        binder.forField(reverso).asRequired("Debes ingresar una respuesta").bind(Flashcard::getReverso, Flashcard::setReverso);
        
        Button saveButton = new Button("Guardar", e -> save());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancelar", e -> close());
        
        getFooter().add(new HorizontalLayout(cancelButton, saveButton));
        add(formLayout);
        
        binder.setBean(new Flashcard());
    }

    private void translateAndSearch(String spanishKeyword) {
        if (spanishKeyword == null || spanishKeyword.isBlank()) return;
        
        Notification loading = Notification.show("Traduciendo a inglés (Paso 1/2)...");
        
        try {
            HttpClient client = HttpClient.newHttpClient();
            // 1. Traducir Español a Japonés para buscar exactamente ese Kanji/Kana en Jisho
            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://api.mymemory.translated.net/get?q=" + URLEncoder.encode(spanishKeyword, StandardCharsets.UTF_8) + "&langpair=es%7Cja"))
                .build();
            
            client.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> {
                    try {
                        ObjectMapper mapper = new ObjectMapper();
                        JsonNode root = mapper.readTree(res.body());
                        String japaneseWordFromMyMemory = root.path("responseData").path("translatedText").asText();
                        
                        getUI().ifPresent(ui -> ui.access(() -> {
                            loading.close();
                            searchJisho(japaneseWordFromMyMemory, spanishKeyword);
                        }));
                    } catch (Exception e) {
                        getUI().ifPresent(ui -> ui.access(() -> {
                            loading.close();
                            Notification.show("Error en traducción: " + e.getMessage());
                        }));
                    }
                }).exceptionally(ex -> {
                    getUI().ifPresent(ui -> ui.access(() -> {
                        loading.close();
                        Notification.show("Error de conexión ES->JA.");
                    }));
                    return null;
                });
        } catch (Exception ex) {
            loading.close();
            Notification.show("Error iniciando búsqueda.");
        }
    }

    private void searchJisho(String japaneseWordFromMyMemory, String spanishKeyword) {
        Notification loading = Notification.show("Buscando en Jisho (Paso 2/2)...");
        
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://jisho.org/api/v1/search/words?keyword=" + URLEncoder.encode(japaneseWordFromMyMemory, StandardCharsets.UTF_8)))
                .build();
            
            client.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> {
                    getUI().ifPresent(ui -> ui.access(() -> {
                        loading.close();
                        parseAndSetJapaneseResult(res.body(), spanishKeyword);
                    }));
                }).exceptionally(ex -> {
                    getUI().ifPresent(ui -> ui.access(() -> {
                        loading.close();
                        Notification.show("Error conectando a Jisho.");
                    }));
                    return null;
                });
        } catch (Exception ex) {
            loading.close();
        }
    }

    private void parseAndSetJapaneseResult(String json, String spanishKeyword) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);
            JsonNode data = root.path("data");
            
            if (data.isArray() && data.size() > 0) {
                JsonNode first = data.get(0);
                JsonNode japaneseNode = first.path("japanese").get(0);
                
                String word = japaneseNode.path("word").asText(""); // Kanji o null
                String reading = japaneseNode.path("reading").asText(""); // Hiragana o Katakana
                
                String kanji = word.isEmpty() ? reading : word;
                String hiragana = toHiragana(reading);
                String katakana = toKatakana(reading);
                String romaji = kanaToRomaji(reading);
                
                // Evitar repetir Kanji si es igual al Hiragana o Katakana (ej. loanwords sin kanji)
                String frenteText;
                if (kanji.equals(hiragana) || kanji.equals(katakana)) {
                    frenteText = hiragana + " / " + katakana;
                } else {
                    frenteText = kanji + " / " + hiragana + " / " + katakana;
                }
                
                String reversoText = romaji + " / " + spanishKeyword;
                
                frente.setValue(frenteText);
                reverso.setValue(reversoText);
                
                Notification success = Notification.show("¡Traducción importada exitosamente!");
                success.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } else {
                Notification.show("No se encontraron resultados para la palabra en Jisho.");
            }
        } catch (Exception e) {
            Notification.show("Error decodificando respuesta de Jisho.");
        }
    }

    private String toKatakana(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= 0x3041 && c <= 0x3096) {
                sb.append((char)(c + 0x60));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private String toHiragana(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= 0x30A1 && c <= 0x30F6) {
                sb.append((char)(c - 0x60));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private String kanaToRomaji(String kana) {
        if (kana == null || kana.isEmpty()) return "";
        
        String[] k = {"a","i","u","e","o","ka","ki","ku","ke","ko","sa","shi","su","se","so","ta","chi","tsu","te","to","na","ni","nu","ne","no","ha","hi","fu","he","ho","ma","mi","mu","me","mo","ya","yu","yo","ra","ri","ru","re","ro","wa","wo","n", "ga","gi","gu","ge","go","za","ji","zu","ze","zo","da","ji","zu","de","do","ba","bi","bu","be","bo","pa","pi","pu","pe","po"};
        String[] h = {"あ","い","う","え","お","か","き","く","け","こ","さ","し","す","せ","そ","た","ち","つ","て","と","な","に","ぬ","ね","の","は","ひ","ふ","へ","ほ","ま","み","む","め","も","や","ゆ","よ","ら","り","る","れ","ろ","わ","を","ん", "が","ぎ","ぐ","げ","ご","ざ","じ","ず","ぜ","ぞ","だ","ぢ","づ","で","ど","ば","び","ぶ","べ","ぼ","ぱ","ぴ","ぷ","ぺ","ぽ"};
        String[] kt = {"ア","イ","ウ","エ","オ","カ","キ","ク","ケ","コ","サ","シ","ス","セ","ソ","タ","チ","ツ","テ","ト","ナ","ニ","ヌ","ネ","ノ","ハ","ヒ","フ","ヘ","ホ","マ","ミ","ム","メ","モ","ヤ","ユ","ヨ","ラ","リ","ル","レ","ロ","ワ","ヲ","ン", "ガ","ギ","グ","ゲ","ゴ","ザ","ジ","ズ","ゼ","ゾ","ダ","ヂ","ヅ","デ","ド","バ","ビ","ブ","ベ","ボ","パ","ピ","プ","ペ","ポ"};
        
        String[] ky = {"kya","kyu","kyo","sha","shu","sho","cha","chu","cho","nya","nyu","nyo","hya","hyu","hyo","mya","myu","myo","rya","ryu","ryo","gya","gyu","gyo","ja","ju","jo","bya","byu","byo","pya","pyu","pyo"};
        String[] hy = {"きゃ","きゅ","きょ","しゃ","しゅ","しょ","ちゃ","ちゅ","ちょ","にゃ","にゅ","にょ","ひゃ","ひゅ","ひょ","みゃ","みゅ","みょ","りゃ","りゅ","りょ","ぎゃ","ぎゅ","ぎょ","じゃ","じゅ","じょ","びゃ","びゅ","びょ","ぴゃ","ぴゅ","ぴょ"};
        String[] kty= {"キャ","キュ","キョ","シャ","シュ","ショ","チャ","チュ","チョ","ニャ","ニュ","ニョ","ヒャ","ヒュ","ヒョ","ミャ","ミュ","ミョ","リャ","リュ","リョ","ギャ","ギュ","ギョ","ジャ","ジュ","ジョ","ビャ","ビュ","ビョ","ピャ","ピュ","ピョ"};
        
        String res = kana;
        
        for(int i = 0; i < hy.length; i++) {
            res = res.replace(hy[i], ky[i]);
            res = res.replace(kty[i], ky[i]);
        }
        
        res = res.replace("っ", "t"); 
        res = res.replace("ッ", "t");
        res = res.replace("ー", "-");
        
        for(int i = 0; i < h.length; i++) {
            res = res.replace(h[i], k[i]);
            res = res.replace(kt[i], k[i]);
        }
        
        return res;
    }

    private void save() {
        if (binder.validate().isOk()) {
            Flashcard flashcard = binder.getBean();
            flashcard.setMazo(mazoActual);
            
            flashcardRepository.save(flashcard);
            
            Notification notification = Notification.show("Flashcard añadida con éxito!");
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            notification.setPosition(Notification.Position.TOP_CENTER);
            
            onSaveCallback.run();
            close();
        }
    }
}
