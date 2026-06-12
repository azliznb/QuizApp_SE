package com.example.quizapp_azzalizainab;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuestionLibrary {
    private static Map<String, List<Question>> questionsByCategory;

    static {
        questionsByCategory = new HashMap<>();

        // Histoire (Images locales et HD)
        List<Question> history = new ArrayList<>();
        history.add(new Question("Qui a découvert l'Amérique en 1492 ?", "Christophe Colomb", "Vasco de Gama", "Christophe Colomb", "q1"));
        history.add(new Question("En quelle année a commencé la Révolution française ?", "1789", "1804", "1789", "q2"));
        history.add(new Question("Qui était le premier président des USA ?", "George Washington", "Abraham Lincoln", "George Washington", "q3"));
        history.add(new Question("Quelle cité antique a été ensevelie par le Vésuve ?", "Pompéi", "Troie", "Pompéi", "q4"));
        history.add(new Question("En quelle année s'est terminé la 2nde Guerre Mondiale ?", "1945", "1918", "1945", "q5"));
        questionsByCategory.put("Histoire", history);

        // Science (Photos HD ciblées)
        List<Question> science = new ArrayList<>();
        science.add(new Question("Quelle est la planète la plus proche du soleil ?", "Mercure", "Vénus", "Mercure", "https://images.unsplash.com/photo-1614732414444-096e5f1122d5?w=500"));
        science.add(new Question("Quelle est la formule chimique de l'eau ?", "H2O", "CO2", "H2O", "https://images.unsplash.com/photo-1548813796-93d42a582f14?w=500"));
        science.add(new Question("Qui a formulé la théorie de la relativité ?", "Albert Einstein", "Isaac Newton", "Albert Einstein", "https://images.unsplash.com/photo-1581091226825-a6a2a5aee158?w=500"));
        science.add(new Question("Quel organe pompe le sang dans le corps ?", "Cœur", "Poumon", "Cœur", "https://images.unsplash.com/photo-1559757175-5700dde675bc?w=500"));
        science.add(new Question("Quelle est la vitesse de la lumière (env) ?", "300 000 km/s", "150 000 km/s", "300 000 km/s", "https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?w=500"));
        questionsByCategory.put("Science", science);

        // Code de la route (Situations réelles)
        List<Question> code = new ArrayList<>();
        code.add(new Question("A cette intersection, je laisse la priorité à droite :", "Oui", "Non", "Non", "https://images.unsplash.com/photo-1563200155-d36f32867808?w=500"));
        code.add(new Question("Ce panneau indique une fin d'interdiction de dépasser :", "Oui", "Non", "Oui", "https://images.unsplash.com/photo-1621905252507-b35492cc74b4?w=500"));
        code.add(new Question("Je peux tourner à gauche à ce feu :", "Oui", "Non", "Non", "https://images.unsplash.com/photo-1596550608933-2895240212a4?w=500"));
        code.add(new Question("Je dois allumer mes feux de croisement ici :", "Oui", "Non", "Oui", "https://images.unsplash.com/photo-1445108849639-1ec3528a961f?w=500"));
        code.add(new Question("La vitesse est limitée à 80 km/h sur cette route :", "Oui", "Non", "Non", "https://images.unsplash.com/photo-1562619741-66bb8248f387?w=500"));
        questionsByCategory.put("Code de la Route", code);

        // Culture Générale
        List<Question> culture = new ArrayList<>();
        culture.add(new Question("Quel est le plus grand océan du monde ?", "Pacifique", "Atlantique", "Pacifique", "https://images.unsplash.com/photo-1439405326854-014607f694d7?w=500"));
        culture.add(new Question("Qui a peint la Joconde ?", "Léonard de Vinci", "Picasso", "Léonard de Vinci", "https://images.unsplash.com/photo-1579783902614-a3fb3927b6a5?w=500"));
        questionsByCategory.put("Culture Générale", culture);
        questionsByCategory.put("Général", history);
    }

    public static List<Question> getQuestions(String category) {
        return questionsByCategory.getOrDefault(category, questionsByCategory.get("Général"));
    }
}
