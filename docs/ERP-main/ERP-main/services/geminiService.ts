
import { GoogleGenAI, Type } from "@google/genai";

const API_KEY = process.env.API_KEY || "";

export class GeminiService {
  private ai: GoogleGenAI | null = null;

  constructor() {
    if (API_KEY) {
      this.ai = new GoogleGenAI({ apiKey: API_KEY });
    }
  }

  async chat(message: string, history: any[] = []) {
    if (!this.ai) {
      return { text: "AI 助手未配置，请设置 GEMINI_API_KEY 环境变量。" };
    }
    
    try {
      // Mocked functions for the ERP system as per PRD 2.8.3
      const getStock = {
        name: 'getStock',
        parameters: {
          type: Type.OBJECT,
          description: '查询商品的当前库存数量',
          properties: {
            goodsName: { type: Type.STRING, description: '商品名称' },
          },
          required: ['goodsName'],
        },
      };

      const response = await this.ai.models.generateContent({
        model: 'gemini-3-flash-preview',
        contents: [
          { role: 'user', parts: [{ text: message }] }
        ],
        config: {
          systemInstruction: `你是一个专业的ERP系统智能助手。你可以帮助用户查询库存、分析销售额、检查订单状态和推荐商品。
          当用户询问关于库存的信息时，请使用 getStock 函数。
          请以友好、简洁的中文回复。`,
          tools: [{ functionDeclarations: [getStock] }],
        },
      });

      return {
        text: response.text,
        functionCalls: response.functionCalls
      };
    } catch (error) {
      console.error("AI Chat Error:", error);
      return { text: "抱歉，AI 助手暂时无法响应您的请求。" };
    }
  }
}

export const gemini = new GeminiService();
