(ns io.github.tomboyo.lily.compiler.cg.operations-v2
  (:require [io.github.tomboyo.lily.compiler.cg.interop.ast :as ast]
            [io.github.tomboyo.lily.compiler.cg.string-template :as st])
  (:import (io.github.tomboyo.lily.compiler.ast AstOperation AstOperations SimpleName)
           (io.github.tomboyo.lily.compiler.cg Source)))

(defn operation [^AstOperation operation]
  ;TODO: lowerCamelCase should live in the template. Make the name literally an array!
  {:name          (.lowerCamelCase (.operationName operation))
   :method        (.method operation)
   :pathTemplate  (.relativePath operation)
   :queryTemplate "TODO"
   :queryStyles   {}
   })

(defn render [^AstOperations operations]
  (Source.
    (.name operations)
    (.render (st/operations
               {:type (ast/asType operations)
                :operations (map operation (.operations operations))}))))

(comment
  (.render (st/operations
             {:type       {:package "com.example" :name "Operations"}
              :operations [{:name          (.lowerCamelCase (SimpleName/of "getFoo"))
                            :method        "GET",
                            :pathTemplate  "/foo/{;bar}"
                            :queryTemplate "{?baz*}"
                            :queryStyles   {"baz" "deepObject"}
                            }]})))