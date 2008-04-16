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
package us.asciiroth.client.items;

/**
 * A marker interface that indicates the item is a form of ammunition. 
 * All this really means is that the item, when it lands after flying, 
 * is removed from the map.
 * <p>
 * The getName method is there simply because it appears, if it is not, 
 * that GWT compiles away the interface...
 *
 */
public interface Ammunition {}
