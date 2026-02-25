from anthropic import Anthropic
from typing import Dict, Any, List
import json

from ..core.config import settings


class ClaudeService:
    """Service for interacting with Anthropic Claude API."""

    def __init__(self):
        if not settings.ANTHROPIC_API_KEY:
            raise ValueError("ANTHROPIC_API_KEY is not set")
        self.client = Anthropic(api_key=settings.ANTHROPIC_API_KEY)

    def generate_questionnaire(
        self,
        disease_type: str,
        focus_areas: List[str] = None
    ) -> Dict[str, Any]:
        """
        Generate a health questionnaire based on disease type using Claude AI.

        Args:
            disease_type: The type of disease to generate questions for
            focus_areas: Optional list of specific areas to focus on

        Returns:
            Dictionary containing questionnaire title, description, and questions
        """
        focus_areas_str = ", ".join(focus_areas) if focus_areas else "general symptoms, risk factors, and medical history"

        prompt = f"""You are a medical professional creating a health questionnaire for {disease_type}.

Please create a comprehensive questionnaire focusing on: {focus_areas_str}.

Return your response in the following JSON format:
{{
    "title": "Questionnaire title",
    "description": "Brief description of the questionnaire",
    "questions": [
        {{
            "id": "q1",
            "type": "multiple_choice|text|scale|yes_no",
            "question": "The question text",
            "options": ["Option 1", "Option 2", ...],  // for multiple_choice
            "required": true
        }}
    ]
}}

Generate 8-12 relevant questions. Ensure the questions are clear, non-technical, and cover:
1. Symptoms and their severity
2. Duration and frequency of symptoms
3. Risk factors
4. Medical history
5. Lifestyle factors

Return ONLY the JSON, no additional text."""

        try:
            message = self.client.messages.create(
                model="claude-3-5-sonnet-20241022",
                max_tokens=2000,
                messages=[{
                    "role": "user",
                    "content": prompt
                }]
            )

            response_text = message.content[0].text
            # Parse JSON from response
            questionnaire_data = json.loads(response_text)
            return questionnaire_data

        except Exception as e:
            raise Exception(f"Error generating questionnaire: {str(e)}")

    def analyze_questionnaire(
        self,
        answers: Dict[str, Any],
        disease_type: str
    ) -> Dict[str, Any]:
        """
        Analyze questionnaire answers using Claude AI.

        Args:
            answers: User's questionnaire answers
            disease_type: The disease type being assessed

        Returns:
            Dictionary containing analysis results and recommendations
        """
        prompt = f"""You are a medical professional analyzing a health questionnaire for {disease_type}.

The user's answers are:
{json.dumps(answers, indent=2)}

Please analyze these responses and provide:

1. Risk Assessment: Evaluate the user's risk level (low, medium, high)
2. Key Findings: Summarize the most important observations
3. Recommendations: Provide actionable health recommendations
4. When to See a Doctor: Indicate if urgent medical attention is needed
5. Follow-up Actions: Suggest next steps

Return your analysis in the following JSON format:
{{
    "risk_level": "low|medium|high",
    "confidence_score": 0.85,
    "key_findings": ["finding 1", "finding 2"],
    "recommendations": ["recommendation 1", "recommendation 2"],
    "urgent_attention": false,
    "follow_up_actions": ["action 1", "action 2"],
    "summary": "Brief overall summary"
}}

Return ONLY the JSON, no additional text."""

        try:
            message = self.client.messages.create(
                model="claude-3-5-sonnet-20241022",
                max_tokens=2000,
                messages=[{
                    "role": "user",
                    "content": prompt
                }]
            )

            response_text = message.content[0].text
            analysis_data = json.loads(response_text)
            return analysis_data

        except Exception as e:
            raise Exception(f"Error analyzing questionnaire: {str(e)}")

    def collect_health_data(
        self,
        conversation: str
    ) -> Dict[str, Any]:
        """
        Extract structured health data from a natural language conversation.

        Args:
            conversation: Natural language text from the user

        Returns:
            Dictionary containing extracted health data
        """
        prompt = f"""Extract structured health information from the following user input:

"{conversation}"

Please extract and categorize the information into:
- symptoms (list of symptoms mentioned)
- severity (mild/moderate/severe if mentioned)
- duration (how long they've had symptoms)
- medications (any medications mentioned)
- allergies (any allergies mentioned)
- medical_history (relevant past medical history)

Return your analysis in the following JSON format:
{{
    "data_type": "symptoms" | "medication" | "general",
    "extracted_data": {{
        "symptoms": [],
        "severity": null,
        "duration": null,
        "medications": [],
        "allergies": [],
        "medical_history": [],
        "notes": "Any additional relevant information"
    }},
    "confidence_score": 0.85,
    "suggested_questions": ["question 1 to ask", "question 2 to ask"]
}}

Return ONLY the JSON, no additional text."""

        try:
            message = self.client.messages.create(
                model="claude-3-5-sonnet-20241022",
                max_tokens=1500,
                messages=[{
                    "role": "user",
                    "content": prompt
                }]
            )

            response_text = message.content[0].text
            extracted_data = json.loads(response_text)
            return extracted_data

        except Exception as e:
            raise Exception(f"Error extracting health data: {str(e)}")

    def analyze_health_record(
        self,
        health_data: Dict[str, Any],
        data_type: str
    ) -> Dict[str, Any]:
        """
        Analyze health record data using Claude AI.

        Args:
            health_data: Health data to analyze
            data_type: Type of health data (e.g., "vital_signs", "lab_results")

        Returns:
            Dictionary containing analysis results
        """
        prompt = f"""You are analyzing health data of type: {data_type}

The health data is:
{json.dumps(health_data, indent=2)}

Please provide:
1. Overall assessment (normal/abnormal/concerning)
2. Key observations
3. Potential concerns or red flags
4. Recommendations

Return your analysis in the following JSON format:
{{
    "assessment": "normal|abnormal|concerning",
    "confidence_score": 0.85,
    "key_observations": ["observation 1", "observation 2"],
    "concerns": ["concern 1 if any"],
    "recommendations": ["recommendation 1", "recommendation 2"],
    "follow_up_needed": true/false,
    "summary": "Brief summary"
}}

Return ONLY the JSON, no additional text."""

        try:
            message = self.client.messages.create(
                model="claude-3-5-sonnet-20241022",
                max_tokens=1500,
                messages=[{
                    "role": "user",
                    "content": prompt
                }]
            )

            response_text = message.content[0].text
            analysis_data = json.loads(response_text)
            return analysis_data

        except Exception as e:
            raise Exception(f"Error analyzing health record: {str(e)}")


# Create a singleton instance
_claude_service = None


def get_claude_service() -> ClaudeService:
    """Get or create the Claude service singleton."""
    global _claude_service
    if _claude_service is None:
        _claude_service = ClaudeService()
    return _claude_service
