package com.chat.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chat.entity.DifficultyLevel;
import com.chat.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {


    List<Question> findByTopicId(Long topicId);

	List<Question> findByTopic_Subject_Exam_Id(Long examId);

	List<Question> findByTopicIdAndDifficulty(Long topicId, DifficultyLevel level);

}

