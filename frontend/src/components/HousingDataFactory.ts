import { APIHousingData, TransformedHousingData } from './types'; 

export class HousingDataFactory {
    static transformData(rawData: APIHousingData): TransformedHousingData[] {
      return Object.entries(rawData).map(([city, values]) => {
        const { starts, completions } = values;
  
        const singlesStarts = starts.reduce((sum, record) => sum + (record.singlesStarts || 0), 0);
        const semisStarts = starts.reduce((sum, record) => sum + (record.semisStarts || 0), 0);
        const rowStarts = starts.reduce((sum, record) => sum + (record.rowStarts || 0), 0);
        const apartmentsStarts = starts.reduce((sum, record) => sum + (record.aptOtherStarts || 0), 0);
  
        const singlesCompletions = completions.reduce((sum, record) => sum + (record.singlesComplete || 0), 0);
        const semisCompletions = completions.reduce((sum, record) => sum + (record.semisComplete || 0), 0);
        const rowCompletions = completions.reduce((sum, record) => sum + (record.rowComplete || 0), 0);
        const apartmentsCompletions = completions.reduce((sum, record) => sum + (record.aptOtherComplete || 0), 0);
  
        return {
          city,
          singlesStarts,
          semisStarts,
          rowStarts,
          apartmentsStarts,
          singlesCompletions,
          semisCompletions,
          rowCompletions,
          apartmentsCompletions,
        };
      });
    }
  }