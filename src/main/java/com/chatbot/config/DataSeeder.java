package com.chatbot.config;

import com.chatbot.entity.Faq;
import com.chatbot.entity.User;
import com.chatbot.nlp.KeywordExtractor;
import com.chatbot.repository.FaqRepository;
import com.chatbot.repository.UserRepository;
import com.chatbot.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * DataSeeder populates the database with initial data on startup.
 * Only seeds if the database is empty.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private FaqRepository faqRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private KeywordExtractor keywordExtractor;
    @Autowired private ChatService chatService;

    @Override
    public void run(String... args) {
        seedAdminUser();
        seedFaqs();
        chatService.rebuildDictionary();
        System.out.println("✅ Database seeded successfully!");
    }

    private void seedAdminUser() {
        if (userRepository.count() == 0) {
            User admin = User.builder()
                    .name("Admin")
                    .email("admin@chatbot.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role("ADMIN")
                    .build();
            userRepository.save(admin);
            System.out.println("👤 Default admin created: admin@chatbot.com / admin123");
        }
    }

    private void seedFaqs() {
        if (faqRepository.count() > 0) return;

        List<Faq> faqs = List.of(
            // Programming
            createFaq("What is Java?",
                "Java is a high-level, object-oriented programming language developed by Sun Microsystems (now owned by Oracle). It follows the principle of 'Write Once, Run Anywhere' (WORA), meaning Java programs can run on any platform that has a Java Virtual Machine (JVM). Java is widely used for building desktop applications, web applications, mobile apps (Android), enterprise software, and distributed systems.",
                "Programming"),
            createFaq("What is Python?",
                "Python is a high-level, interpreted programming language known for its simple and readable syntax. Created by Guido van Rossum, Python supports multiple programming paradigms including procedural, object-oriented, and functional programming. It is widely used in web development (Django, Flask), data science, machine learning, artificial intelligence, automation, and scripting.",
                "Programming"),
            createFaq("What is SQL?",
                "SQL (Structured Query Language) is a standard language for managing and manipulating relational databases. It is used to perform operations like creating tables, inserting data, querying records, updating data, and deleting records. Popular SQL databases include MySQL, PostgreSQL, Oracle, and SQL Server. Key SQL commands include SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, and DROP.",
                "Programming"),
            createFaq("What is Spring Boot?",
                "Spring Boot is a Java-based framework that simplifies the development of production-ready Spring applications. It provides auto-configuration, embedded servers (like Tomcat), and starter dependencies to reduce boilerplate code. Spring Boot is ideal for building microservices, REST APIs, and web applications. Key features include dependency injection, Spring Data JPA for database access, and Spring Security for authentication.",
                "Programming"),
            createFaq("What is OOP?",
                "Object-Oriented Programming (OOP) is a programming paradigm based on the concept of 'objects', which contain data (fields/attributes) and code (methods). The four main principles of OOP are: 1) Encapsulation — bundling data and methods together, 2) Inheritance — deriving new classes from existing ones, 3) Polymorphism — one interface, multiple implementations, 4) Abstraction — hiding complex implementation details. Java, Python, C++, and C# are popular OOP languages.",
                "Programming"),
            createFaq("What is React?",
                "React is a JavaScript library developed by Facebook (Meta) for building user interfaces, particularly single-page applications. It uses a component-based architecture and a virtual DOM for efficient rendering. Key concepts include JSX (JavaScript XML), components, props, state management, hooks, and the React lifecycle. React is often used with tools like Redux, React Router, and Next.js.",
                "Programming"),
            createFaq("What is Machine Learning?",
                "Machine Learning (ML) is a subset of Artificial Intelligence that enables systems to learn and improve from experience without being explicitly programmed. ML algorithms build mathematical models from training data to make predictions or decisions. Types of ML include: 1) Supervised Learning (classification, regression), 2) Unsupervised Learning (clustering, dimensionality reduction), 3) Reinforcement Learning. Popular ML libraries include scikit-learn, TensorFlow, and PyTorch.",
                "Programming"),
            createFaq("What is AI?",
                "Artificial Intelligence (AI) is the simulation of human intelligence in machines programmed to think and learn. AI encompasses various subfields including Machine Learning, Natural Language Processing, Computer Vision, Robotics, and Expert Systems. AI applications include virtual assistants (Siri, Alexa), self-driving cars, recommendation systems, medical diagnosis, and language translation. AI is broadly categorized into Narrow AI (task-specific) and General AI (human-level intelligence).",
                "Programming"),
            createFaq("What is HTML and CSS?",
                "HTML (HyperText Markup Language) is the standard markup language for creating web pages. It defines the structure and content of web pages using elements like headings, paragraphs, links, images, and forms. CSS (Cascading Style Sheets) is used to style and layout HTML elements — controlling colors, fonts, spacing, positioning, and responsive design. Together, HTML and CSS form the foundation of web development.",
                "Programming"),
            createFaq("What is Git?",
                "Git is a distributed version control system used to track changes in source code during software development. Created by Linus Torvalds, Git allows multiple developers to work on the same codebase simultaneously. Key concepts include repositories, branches, commits, merges, pull requests, and conflict resolution. GitHub, GitLab, and Bitbucket are popular platforms for hosting Git repositories and enabling collaboration.",
                "Programming"),

            // Career
            createFaq("How to prepare for placement?",
                "To prepare for placements: 1) Master Data Structures & Algorithms — practice on LeetCode, HackerRank, and CodeChef. 2) Build strong projects — include at least 2-3 projects on your resume. 3) Practice aptitude and reasoning — companies test quantitative, logical, and verbal ability. 4) Improve communication skills — practice mock interviews. 5) Learn system design basics. 6) Build a strong resume highlighting skills, projects, and achievements. 7) Practice company-specific previous year questions.",
                "Career"),
            createFaq("How to write a good resume?",
                "Resume tips for freshers: 1) Keep it one page. 2) Include sections: Contact Info, Education, Skills, Projects, Certifications, Achievements. 3) Use action verbs (Developed, Implemented, Designed). 4) Quantify achievements when possible. 5) Tailor your resume for each job application. 6) List technical skills prominently. 7) Include links to GitHub, LinkedIn, and portfolio. 8) Use a clean, professional format. 9) Proofread for errors. 10) Avoid irrelevant personal information.",
                "Career"),
            createFaq("How to prepare for an interview?",
                "Interview preparation tips: 1) Research the company thoroughly. 2) Review common technical interview questions for your role. 3) Practice coding problems on a whiteboard or paper. 4) Prepare STAR method answers for behavioral questions (Situation, Task, Action, Result). 5) Review your resume and be ready to discuss every point. 6) Practice mock interviews with peers. 7) Dress professionally. 8) Prepare thoughtful questions to ask the interviewer. 9) Be punctual and confident.",
                "Career"),
            createFaq("What are the best programming languages to learn?",
                "Top programming languages for 2024-25: 1) Python — #1 for AI/ML, data science, and automation. 2) JavaScript — essential for web development (frontend & backend). 3) Java — enterprise applications, Android development. 4) C++ — competitive programming, game development, system programming. 5) SQL — database management (essential for all developers). 6) TypeScript — typed JavaScript for large-scale apps. 7) Go — cloud/DevOps, microservices. 8) Rust — system programming, performance-critical applications.",
                "Career"),
            createFaq("How to get an internship?",
                "Internship tips: 1) Start applying early (6 months before). 2) Build a portfolio with projects on GitHub. 3) Create a LinkedIn profile and network actively. 4) Apply on platforms like Internshala, LinkedIn, AngelList, and company career pages. 5) Contribute to open-source projects. 6) Attend hackathons and coding competitions. 7) Ask professors and seniors for referrals. 8) Prepare a strong cover letter. 9) Follow up after applying. 10) Be open to unpaid internships initially for experience.",
                "Career"),

            // College
            createFaq("What are the college timings?",
                "General college timings are from 9:00 AM to 4:30 PM, Monday to Friday. Lab sessions may extend until 5:30 PM. Saturday may have optional sessions or extracurricular activities. Please check with your department for the specific timetable as timings may vary by semester and branch.",
                "College"),
            createFaq("Who are the faculty members?",
                "Faculty information varies by department. Please visit the college website or department notice board for the complete list of faculty members, their specializations, and contact details. You can also check the college ERP portal for faculty assignments for your current semester courses.",
                "College"),
            createFaq("What are the important college events?",
                "Major college events typically include: 1) Technical Fest — coding competitions, hackathons, workshops. 2) Cultural Fest — music, dance, drama performances. 3) Sports Meet — inter-college and intra-college competitions. 4) Placement Drive — campus recruitment by companies. 5) Guest Lectures — industry experts share knowledge. 6) Workshops — hands-on training in new technologies. Check the college event calendar for specific dates.",
                "College"),
            createFaq("What are project ideas for students?",
                "Great project ideas for college students: 1) AI Chatbot (like this one!) — Java/Python + NLP. 2) E-commerce Website — React + Node.js + MongoDB. 3) Weather App — API integration + frontend. 4) Student Management System — Java + MySQL + Spring Boot. 5) Expense Tracker — Android + SQLite. 6) Portfolio Website — HTML + CSS + JavaScript. 7) Quiz Application — React + Firebase. 8) Library Management System — Java + JDBC. 9) Social Media Dashboard — React + APIs. 10) Image Recognition App — Python + TensorFlow.",
                "College"),

            // General
            createFaq("How to learn programming?",
                "Steps to learn programming effectively: 1) Start with one language (Python or Java recommended). 2) Learn fundamentals — variables, loops, functions, OOP. 3) Practice daily on coding platforms (LeetCode, HackerRank). 4) Build projects — start small, increase complexity. 5) Read documentation and follow tutorials. 6) Join coding communities (Stack Overflow, Reddit, Discord). 7) Contribute to open-source. 8) Watch YouTube tutorials and take online courses (Udemy, Coursera). 9) Don't just watch — code along! 10) Be consistent and patient.",
                "General"),
            createFaq("What are the best online learning platforms?",
                "Top platforms for learning: 1) Coursera — university courses (Stanford, MIT). 2) Udemy — affordable practical courses. 3) edX — free courses from top universities. 4) YouTube — free tutorials (freeCodeCamp, Traversy Media). 5) LeetCode — competitive programming practice. 6) HackerRank — coding challenges and certifications. 7) GeeksforGeeks — DSA and interview prep. 8) Codecademy — interactive coding lessons. 9) Khan Academy — fundamentals. 10) Pluralsight — professional development.",
                "General")
        );

        faqRepository.saveAll(faqs);
        System.out.println("📚 " + faqs.size() + " FAQs seeded successfully!");
    }

    private Faq createFaq(String question, String answer, String category) {
        String keywords = keywordExtractor.extractKeywordsAsString(question + " " + answer);
        return Faq.builder()
                .question(question)
                .answer(answer)
                .category(category)
                .keywords(keywords)
                .build();
    }
}
