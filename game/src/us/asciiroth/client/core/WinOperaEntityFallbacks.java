/**
 * Copyright 2008 Alx Dark
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *     http://www.apache.org/licenses/LICENSE-2.0
 *     
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.    
 */
package us.asciiroth.client.core;

/**
 * These are Windows. 
 */
public class WinOperaEntityFallbacks extends NoEntityFallbacks {
    public WinOperaEntityFallbacks() {
        fallbacks.put("&prop;", "&fnof;"); // Fish
        fallbacks.put("&#8803;", "&equiv;"); // Bookshelf
    }
    @Override
    public String fallback(String entity) {
        String fallback = fallbacks.get(entity);
        return (fallback == null) ? entity : fallback;
    }
}
