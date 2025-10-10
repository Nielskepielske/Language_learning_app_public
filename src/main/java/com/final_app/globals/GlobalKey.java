package com.final_app.globals;

public enum GlobalKey {
  OPENAI("OPENAI_API_KEY"),
  DBMODE("DB_MODE"),
  FIREBASE("FIREBASE_API_KEY");

  private String value;

  public String getValue() {
    return this.value;
  }

  GlobalKey(String value) {
    this.value = value;
  }

}
